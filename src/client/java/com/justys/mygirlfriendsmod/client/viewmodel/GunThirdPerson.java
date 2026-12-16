package com.justys.mygirlfriendsmod.client.viewmodel;

import com.justys.mygirlfriendsmod.item.GunItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

// the gun in third person (f5, or what other people see): the same 3d model and the same
// animations as the first person viewmodel, held by the players real arms
//
// how it works: the viewmodel is animated around the camera (the eye). so in third person the eye
// is the players head, each arm gets pointed at where that hand is in the viewmodel, and the gun
// gets drawn in the main hand turned the way the viewmodel has it. so recoil, reload, inspect,
// pick up and put down all show up on the player
//
// ur own player uses the same animator as first person. other players play whatever clip the
// server says they started (RemoteGunAnims). mobs holding a gun just get the first frame of idle
public final class GunThirdPerson {
	private GunThirdPerson() {}

	// how far up the arm box the hand is from the middle of the box, in blocks
	private static final float TO_HAND = 0.3F;

	// rn the guns are the exact same size in third person as in first person (SMALLER = 1 and
	// LONGEST is so big it never kicks in). the first person models are big tho, the musket is 4
	// and a half blocks long. if u ever want them smaller in third person: every gun is drawn at
	// SMALLER of its size, and if its still longer than LONGEST blocks after that it gets shrunk
	// down to LONGEST
	private static final float SMALLER = 1.0F;
	private static final float LONGEST = 100F;
	private static final Map<Viewmodel, Float> SIZES = new WeakHashMap<>();

	// how much to shrink this gun in third person (1 = not at all)
	private static float size(Viewmodel viewmodel) {
		return SIZES.computeIfAbsent(viewmodel, vm -> {
			Viewmodel.Clip idle = vm.clips.get("idle");
			if (idle == null || idle.frames().length == 0) return SMALLER;
			float[] pose = idle.frames()[0];
			Vector3f low = new Vector3f(Float.MAX_VALUE), high = new Vector3f(-Float.MAX_VALUE), point = new Vector3f();
			for (Viewmodel.Mesh mesh : vm.meshes) {
				if (hidden(pose, mesh.bone())) continue;
				Matrix4f bone = bone(pose, mesh.bone());
				float[] p = mesh.positions();
				for (int i = 0; i + 2 < p.length; i += 3) {
					bone.transformPosition(point.set(p[i], p[i + 1], p[i + 2]));
					low.min(point);
					high.max(point);
				}
			}
			float length = high.sub(low).length();
			return length * SMALLER > LONGEST ? LONGEST / length : SMALLER;
		});
	}

	// ---- where the end of the barrel is, for the muzzle flash and smoke ----
	// the server puts the flash where the first person gun has its muzzle. in third person the gun
	// is somewhere else (and smaller) so every time a gun gets drawn on a player we remember where
	// the end of its barrel was in the world, and GunParticle moves the flash and smoke there
	private record Muzzle(Vec3 at, long nanos) {}

	private static final Map<Integer, Muzzle> MUZZLES = new HashMap<>();
	private static final Map<Viewmodel, Vector3f> BARREL_ENDS = new WeakHashMap<>();

	// where that players third person muzzle is rn, null if their gun wasnt drawn in third person
	// in the last quarter second (so null when its u in first person)
	public static Vec3 muzzle(int entity) {
		Muzzle muzzle = MUZZLES.get(entity);
		return muzzle == null || System.nanoTime() - muzzle.nanos() > 250_000_000L ? null : muzzle.at();
	}

	// the end of the barrel compared to the Handle bone: the middle of the most forward bit of the gun
	private static Vector3f barrelEnd(Viewmodel viewmodel) {
		return BARREL_ENDS.computeIfAbsent(viewmodel, vm -> {
			Viewmodel.Clip idle = vm.clips.get("idle");
			int handle = vm.bones.indexOf("Handle");
			if (idle == null || idle.frames().length == 0 || handle < 0) return new Vector3f();
			float[] pose = idle.frames()[0];
			Matrix4f bone = bone(pose, handle);
			float front = Float.MAX_VALUE;
			Vector3f point = new Vector3f();
			for (int pass = 0; pass < 2; pass++) {
				Vector3f sum = new Vector3f();
				int count = 0;
				for (Viewmodel.Mesh mesh : vm.meshes) {
					if (mesh.bone() != handle) continue;
					float[] p = mesh.positions();
					for (int i = 0; i + 2 < p.length; i += 3) {
						bone.transformPosition(point.set(p[i], p[i + 1], p[i + 2]));
						if (pass == 0) front = Math.min(front, point.z);   // forward is -z
						else if (point.z < front + 0.03F) {
							sum.add(point);
							count++;
						}
					}
				}
				if (pass == 1 && count > 0) return new Matrix4f(bone).invert().transformPosition(sum.div(count));
			}
			return new Vector3f();
		});
	}

	private static void rememberMuzzle(ArmedEntityRenderState state, Viewmodel viewmodel, float[] pose, PoseStack poseStack) {
		if (!(state instanceof AvatarRenderState avatar)) return;
		Minecraft client = Minecraft.getInstance();
		// ur own player also gets drawn in the inventory screen, that one doesnt count
		if (isMe(state) && client.options.getCameraType().isFirstPerson()) return;
		int handle = viewmodel.bones.indexOf("Handle");
		if (handle < 0) return;
		Vector3f end = bone(pose, handle).transformPosition(new Vector3f(barrelEnd(viewmodel)));
		// entities get drawn compared to where the camera is so add that back for the world spot
		poseStack.last().pose().transformPosition(end);
		Vec3 camera = client.gameRenderer.mainCamera().position();
		if (MUZZLES.size() > 512) MUZZLES.clear();
		MUZZLES.put(avatar.id, new Muzzle(camera.add(end.x, end.y, end.z), System.nanoTime()));
	}

	private static boolean isMe(ArmedEntityRenderState state) {
		Minecraft client = Minecraft.getInstance();
		return state instanceof AvatarRenderState avatar && client.player != null && avatar.id == client.player.getId();
	}

	// the gun this player should be shown with, null if none
	private static Viewmodel viewmodelFor(ArmedEntityRenderState state) {
		if (isMe(state)) {
			// the animator says which one, cause a gun thats getting put down is still the one showing
			String shown = ViewmodelAnimator.shownGun();
			return shown.isEmpty() ? null : Viewmodels.get(shown);
		}
		String name = gunName(state);
		return name == null ? null : Viewmodels.get(name);
	}

	// which gun somebody else is shown with: the one theyre putting down if they are, or the one they hold
	private static String gunName(ArmedEntityRenderState state) {
		if (state instanceof AvatarRenderState avatar) {
			String leaving = RemoteGunAnims.puttingDown(avatar.id);
			if (leaving != null) return leaving;
		}
		return state.getMainHandItemStack().getItem() instanceof GunItem gun ? gun.viewmodel() : null;
	}

	private static float[] poseFor(ArmedEntityRenderState state, Viewmodel viewmodel) {
		if (isMe(state)) return ViewmodelAnimator.sample(viewmodel);
		// other players: the server told us what clip they started (RemoteGunAnims)
		if (state instanceof AvatarRenderState avatar) return RemoteGunAnims.pose(avatar.id, gunName(state), viewmodel);
		Viewmodel.Clip idle = viewmodel.clips.get("idle");
		return idle != null && idle.frames().length > 0 ? idle.frames()[0] : null;
	}

	private static Matrix4f bone(float[] pose, int b) {
		int i = b * Viewmodel.STRIDE;
		return new Matrix4f().translationRotateScale(pose[i], pose[i + 1], pose[i + 2],
				pose[i + 3], pose[i + 4], pose[i + 5], pose[i + 6], pose[i + 7]);
	}

	private static boolean hidden(float[] pose, int b) {
		return pose[b * Viewmodel.STRIDE + 7] < 0.001F;
	}

	// where a hand is in the viewmodel (view space, blocks). null if that arm isnt there or is hidden
	private static Vector3f hand(Viewmodel viewmodel, float[] pose, boolean right) {
		for (Viewmodel.Arm arm : viewmodel.arms) {
			if (arm.right() != right || hidden(pose, arm.bone())) continue;
			return bone(pose, arm.bone()).transformPosition(new Vector3f(arm.x(), arm.y() + TO_HAND, arm.z()));
		}
		return null;
	}

	// the heads turn. the viewmodel is animated around the eye so everything goes through this
	private static Quaternionf look(HumanoidModel<?> model) {
		return new Quaternionf().rotationZYX(0, model.head.yRot, model.head.xRot);
	}

	// view space (x right, y up, blocks) to the player models space (x left, y down, pixels) as a direction
	private static Vector3f turn(Quaternionf look, Vector3f view) {
		return look.transform(new Vector3f(-view.x * 16, -view.y * 16, view.z * 16));
	}

	// points an arm (it hangs straight down from the shoulder) at a spot
	private static void aim(ModelPart arm, Vector3f target) {
		Vector3f d = new Vector3f(target).sub(arm.x, arm.y, arm.z);
		if (d.lengthSquared() < 0.0001F) return;
		d.normalize();
		arm.xRot = -(float) Math.acos(Math.max(-1, Math.min(1, d.y)));
		arm.yRot = (float) Math.atan2(-d.x, -d.z);
		arm.zRot = 0;
	}

	// called after minecraft posed the player model (HumanoidModelMixin)
	public static void poseArms(HumanoidModel<?> model, ArmedEntityRenderState state) {
		Viewmodel viewmodel = viewmodelFor(state);
		if (viewmodel == null) return;
		float[] pose = poseFor(state, viewmodel);
		if (pose == null) return;
		Vector3f gunHand = hand(viewmodel, pose, true);
		if (gunHand == null) return;
		Vector3f otherHand = hand(viewmodel, pose, false);
		// left handed players hold it in the left arm, same thing but mirrored
		boolean lefty = state.mainArm == HumanoidArm.LEFT;
		if (lefty) {
			gunHand.x = -gunHand.x;
			if (otherHand != null) otherHand.x = -otherHand.x;
		}
		ModelPart gunArm = lefty ? model.leftArm : model.rightArm;
		ModelPart otherArm = lefty ? model.rightArm : model.leftArm;

		Quaternionf look = look(model);
		Vector3f eye = look.transform(new Vector3f(0, -4, 0)).add(model.head.x, model.head.y, model.head.z);
		aim(gunArm, turn(look, gunHand).add(eye));
		if (otherHand == null) return;
		// the arm is a fixed length so the gun hand doesnt land exactly where the viewmodel has it.
		// the other hand goes to where it is compared to the gun hand so it still meets the gun
		Vector3f reach = new Vector3f(0, 10, 0);
		new Quaternionf().rotationZYX(gunArm.zRot, gunArm.yRot, gunArm.xRot).transform(reach);
		Vector3f realHand = reach.add(gunArm.x, gunArm.y, gunArm.z);
		aim(otherArm, turn(look, new Vector3f(otherHand).sub(gunHand).mul(size(viewmodel))).add(realHand));
	}

	// called instead of minecraft drawing the held item (ItemInHandLayerMixin)
	// gives true if the gun got drawn (or nothing should be) so minecraft skips its own item
	public static boolean submit(HumanoidModel<?> model, ArmedEntityRenderState state, HumanoidArm arm,
			PoseStack poseStack, SubmitNodeCollector collector, int light) {
		if (arm != state.mainArm || !(state instanceof HumanoidRenderState humanoid)) return false;
		Viewmodel viewmodel = viewmodelFor(state);
		if (viewmodel == null) return false;
		float[] pose = poseFor(state, viewmodel);
		if (pose == null) return false;
		Vector3f gunHand = hand(viewmodel, pose, true);
		if (gunHand == null) return false;

		// where the real hand ended up
		Matrix4f before = new Matrix4f(poseStack.last().pose());
		poseStack.pushPose();
		model.translateToHand(humanoid, arm, poseStack);
		poseStack.translate((arm == HumanoidArm.LEFT ? 1 : -1) / 16F, 10 / 16F, 0);
		Vector3f realHand = before.invert().mul(poseStack.last().pose()).getTranslation(new Vector3f());
		poseStack.popPose();

		poseStack.pushPose();
		poseStack.translate(realHand.x, realHand.y, realHand.z);
		poseStack.mulPose(new Matrix4f().rotation(look(model)));
		poseStack.mulPose(new Matrix4f().rotationZ((float) Math.PI));   // model space is upside down compared to view space
		// the viewmodels gun hand goes on the real hand, everything else keeps its place around it
		float size = size(viewmodel);
		poseStack.scale(size, size, size);
		poseStack.translate(-gunHand.x, -gunHand.y, -gunHand.z);
		rememberMuzzle(state, viewmodel, pose, poseStack);
		for (Viewmodel.Mesh mesh : viewmodel.meshes) {
			if (hidden(pose, mesh.bone())) continue;
			poseStack.pushPose();
			poseStack.mulPose(bone(pose, mesh.bone()));
			collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(mesh.texture()), (last, buffer) -> {
				float[] p = mesh.positions(), n = mesh.normals(), uv = mesh.uvs();
				for (int t = 0; t < p.length / 9; t++) {
					// minecraft wants quads here so every triangle just repeats its last corner
					for (int corner = 0; corner < 4; corner++) {
						int v = t * 3 + Math.min(corner, 2);
						buffer.addVertex(last, p[v * 3], p[v * 3 + 1], p[v * 3 + 2])
								.setColor(mesh.color())
								.setUv(uv[v * 2], 1 - uv[v * 2 + 1])
								.setOverlay(OverlayTexture.NO_OVERLAY)
								.setLight(light)
								.setNormal(last, n[v * 3], n[v * 3 + 1], n[v * 3 + 2]);
					}
				}
			});
			poseStack.popPose();
		}
		poseStack.popPose();
		return true;
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
