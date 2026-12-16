package com.justys.mygirlfriendsmod.client.viewmodel;

import com.justys.mygirlfriendsmod.item.GunItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

// draws the guns viewmodel (and both of the players arms) in first person instead of the normal held item
// FirstPersonHandsAndItemsRendererMixin is what calls this
public final class GunViewmodelRenderer {
	private GunViewmodelRenderer() {}

	// how far in front of the eye the sight point sits when ur aiming, in blocks
	private static final float AIM_DISTANCE = 0.45F;

	// gives true if a gun got drawn so minecraft doesnt draw its own hands and items on top
	public static boolean submit(PoseStack poseStack, SubmitNodeCollector collector, PlayerRenderState playerState,
			FirstPersonHandsAndItemsRenderState state) {
		AvatarRenderState avatar = playerState.avatarRenderState;
		if (avatar == null || state.handRenderSelection == null || !state.handRenderSelection.renderMainHand) return false;
		// the animator says which gun is on screen, not the item in ur hand, cause a gun thats
		// getting put down still has to be drawn after uve already switched to something else
		String shown = ViewmodelAnimator.shownGun();
		if (shown.isEmpty()) return false;
		Viewmodel viewmodel = Viewmodels.get(shown);
		if (viewmodel == null) return false;
		float[] pose = ViewmodelAnimator.sample(viewmodel);
		if (pose == null) return false;

		int light = avatar.lightCoords;
		poseStack.pushPose();
		// no sway: minecraft makes held items lag behind the camera a bit when u turn, the guns dont
		// do that, they stay locked where the animation puts them
		float aim = ViewmodelAnimator.aimAmount();

		Matrix4f[] bones = new Matrix4f[viewmodel.bones.size()];
		boolean[] hidden = new boolean[bones.length];
		for (int b = 0; b < bones.length; b++) {
			int i = b * Viewmodel.STRIDE;
			float scale = pose[i + 7];
			hidden[b] = scale < 0.001F;   // a bone scaled down to nothing hides its pieces (like a used cartridge)
			bones[b] = new Matrix4f().translationRotateScale(pose[i], pose[i + 1], pose[i + 2],
					pose[i + 3], pose[i + 4], pose[i + 5], pose[i + 6], scale);
		}

		// if the Camera bone is animated (recoil kick and stuff) the gun gets drawn the way the
		// PlayerView camera sees it in blender, so it looks the same in game as in the camera view
		int camera = viewmodel.bones.indexOf("Camera");
		if (camera >= 0) poseStack.mulPose(new Matrix4f(bones[camera]).invert());

		// aiming down the sights: move everything (gun and arms together) so the sight point sits
		// right in front of the eye with the barrel pointing straight ahead. its worked out from the
		// first frame of idle so the fire and idle clips still move the gun while ur aiming
		if (aim > 0) {
			Viewmodel.Clip idle = viewmodel.clips.get("idle");
			int handle = viewmodel.bones.indexOf("Handle");
			if (idle != null && idle.frames().length > 0 && handle >= 0) {
				float[] f = idle.frames()[0];
				int i = handle * Viewmodel.STRIDE;
				Matrix4f toSights = new Matrix4f()
						.translation(-viewmodel.sight[0], -viewmodel.sight[1], -AIM_DISTANCE - viewmodel.sight[2])
						.mul(new Matrix4f().translationRotateScale(f[i], f[i + 1], f[i + 2], f[i + 3], f[i + 4], f[i + 5], f[i + 6], 1).invert());
				Vector3f move = toSights.getTranslation(new Vector3f()).mul(aim);
				Quaternionf turn = new Quaternionf().slerp(toSights.getNormalizedRotation(new Quaternionf()), aim);
				poseStack.mulPose(new Matrix4f().translationRotate(move.x, move.y, move.z, turn));
			}
		}

		for (Viewmodel.Mesh mesh : viewmodel.meshes) {
			if (hidden[mesh.bone()]) continue;
			poseStack.pushPose();
			poseStack.mulPose(bones[mesh.bone()]);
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

		if (!avatar.isInvisible) {
			PlayerModel model = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(avatar).getModel();
			Identifier skin = avatar.skin.body().texturePath();
			for (Viewmodel.Arm arm : viewmodel.arms) {
				if (hidden[arm.bone()]) continue;
				ModelPart part = arm.right() ? model.rightArm : model.leftArm;
				part.resetPose();
				part.visible = true;
				part.setPos(0, 0, 0);
				part.setRotation(0, 0, 0);
				(arm.right() ? model.rightSleeve : model.leftSleeve).visible = arm.right() ? avatar.showRightSleeve : avatar.showLeftSleeve;
				poseStack.pushPose();
				poseStack.mulPose(bones[arm.bone()]);
				poseStack.translate(arm.x(), arm.y(), arm.z());
				// the arm box hangs off the shoulder joint: 4 px wide, 12 px long, hand is at +10 px
				// so center it on the viewmodels arm box, the hand end points up (+Y) in the rest pose
				poseStack.translate(arm.right() ? 1 / 16F : -1 / 16F, -4 / 16F, 0);
				collector.submitModelPart(part, poseStack, RenderTypes.entityTranslucent(skin), light, OverlayTexture.NO_OVERLAY, null);
				poseStack.popPose();
			}
		}
		poseStack.popPose();
		return true;
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
