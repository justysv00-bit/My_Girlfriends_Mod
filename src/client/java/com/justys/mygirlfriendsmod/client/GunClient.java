package com.justys.mygirlfriendsmod.client;

import com.justys.mygirlfriendsmod.gun.GunEntities;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import com.justys.mygirlfriendsmod.gun.GunAnimPayload;
import com.justys.mygirlfriendsmod.gun.GoreHitPayload;
import com.justys.mygirlfriendsmod.gun.GoreRayPayload;
import com.justys.mygirlfriendsmod.client.viewmodel.RemoteGunAnims;
import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.client.viewmodel.Viewmodel;
import com.justys.mygirlfriendsmod.client.viewmodel.ViewmodelAnimator;
import com.justys.mygirlfriendsmod.client.viewmodel.Viewmodels;
import com.justys.mygirlfriendsmod.gun.GunActionPayload;
import com.justys.mygirlfriendsmod.gun.GunSounds;
import com.justys.mygirlfriendsmod.item.GunItem;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.ItemStack;

// the client side of the guns, it picks which viewmodel clip plays and tells the server when the gun fires or reloads
//
// left click fires, holding right click aims down the sights, R reloads, Y inspects
// and pulling the gun out plays equip
// u can only aim while the gun is idle or firing, reloading or inspecting drops the aim
// the animations are the timing: u cant fire till the clip thats playing is done, and a reload
// only counts when its clip finishes (so if u swap items halfway nothing gets loaded)
//
// clips a gun can have: idle, equip, fire, inspect
//   guns that load in 1 go (the flintlocks): reload
//   guns that load 1 at a time (the lever shotgun): reload_start, shell_insert (once per shell), reload_end
//   and cycle, it plays right after fire if the gun has it (working the lever)
public final class GunClient {
	private GunClient() {}

	private static KeyMapping reloadKey;
	private static KeyMapping inspectKey;
	// how much of the normal fov is left when ur aiming all the way (smaller = more zoom)
	public static final float AIM_ZOOM = 0.8F;
	private static int loaded;        // how many shots the gun will have, counted up while shells go in

	public static void initialize() {
		reloadKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.my_girlfriends_mod.reload", InputConstants.KEY_R, KeyMapping.Category.GAMEPLAY));
		inspectKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.my_girlfriends_mod.inspect", InputConstants.KEY_Y, KeyMapping.Category.GAMEPLAY));

		GunParticle.register();
		BulletHoleParticle.register();
		BloodParticle.register();

		// F3+T (or switching resource packs) reads the viewmodel files again
		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(MyGirlfriendsMod.id("viewmodels"),
				(ResourceManagerReloadListener) manager -> Viewmodels.clear());

		// the grenade flying thru the air is drawn as the grenade item, like a thrown snowball
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, GunEntities.GRENADE, ThrownItemRenderer::new);
		// tell the server every time a gun clip starts so other players see it, and listen for theirs
		ViewmodelAnimator.onPlay = (gun, clip) -> {
			if (Minecraft.getInstance().getConnection() != null && ClientPlayNetworking.canSend(GunAnimPayload.TYPE)) {
				ClientPlayNetworking.send(new GunAnimPayload(0, gun, clip));
			}
		};
		ClientPlayNetworking.registerGlobalReceiver(GunAnimPayload.TYPE, (payload, context) ->
				context.client().execute(() -> RemoteGunAnims.start(payload.entity(), payload.gun(), payload.clip())));
		ClientPlayNetworking.registerGlobalReceiver(GoreHitPayload.TYPE, (payload, context) -> context.client().execute(() -> Gore.hit(payload)));
		ClientPlayNetworking.registerGlobalReceiver(GoreRayPayload.TYPE, (payload, context) -> context.client().execute(() -> Gore.ray(payload)));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			Gore.tick(client);
			boolean reload = reloadKey.consumeClick(), inspect = inspectKey.consumeClick();
			while (reloadKey.consumeClick() || inspectKey.consumeClick()) { /* throw away extra presses */ }

			if (client.player == null) {
				RemoteGunAnims.clear();
				BloodParticle.forget();
				ViewmodelAnimator.reset();
				ViewmodelAnimator.setAiming(false);
				return;
			}
			if (!(client.player.getMainHandItem().getItem() instanceof GunItem gun)) {
				// not holding a gun, but one might still be playing its put down clip so keep that moving
				ViewmodelAnimator.hold("", -1);
				ViewmodelAnimator.setAiming(false);
				Viewmodel leavingModel = ViewmodelAnimator.shownGun().isEmpty() ? null : Viewmodels.get(ViewmodelAnimator.shownGun());
				if (leavingModel != null) ViewmodelAnimator.sample(leavingModel);
				return;
			}
			ViewmodelAnimator.hold(gun.viewmodel(), client.player.getInventory().getSelectedSlot());
			if (ViewmodelAnimator.isLeaving()) {
				// the gun u had before is still getting put down, the new one waits
				ViewmodelAnimator.setAiming(false);
				Viewmodel leavingModel = Viewmodels.get(ViewmodelAnimator.shownGun());
				if (leavingModel != null) ViewmodelAnimator.sample(leavingModel);
				return;
			}
			// the idle sway only plays while ur actually moving, and faster when u sprint
			double speed = client.player.getDeltaMovement().horizontalDistanceSqr();
			ViewmodelAnimator.setMoving(speed > 0.0009, client.player.isSprinting());
			// leaning: strafing left or right with a gun out tilts the view a tiny bit that way
			tiltTarget = client.player.xxa * TILT_DEGREES;
			// an empty gun keeps its hammer down till its reloaded. the server takes a moment to say the
			// gun is loaded again after the reload clip, justReloaded covers that so the hammer doesnt flick
			if (justReloaded > 0) justReloaded--;
			ViewmodelAnimator.setSpent(justReloaded == 0 && GunItem.ammo(client.player.getMainHandItem()) <= 0);
			// keep the clips moving even when the viewmodel isnt on screen (third person), or equip would never finish
			Viewmodel viewmodel = Viewmodels.get(gun.viewmodel());
			if (viewmodel != null) ViewmodelAnimator.sample(viewmodel);
			String clip = ViewmodelAnimator.current();
			ViewmodelAnimator.setAiming(client.options.keyUse.isDown() && client.gui.screen() == null
					&& (clip.equals("idle") || clip.equals("fire") || clip.equals("cycle")));
			if (client.gui.screen() != null || !ViewmodelAnimator.isIdle()) return;
			if (reload) {
				startReload(gun, GunItem.ammo(client.player.getMainHandItem()));
			} else if (inspect) {
				ViewmodelAnimator.play("inspect", "idle");
			}
		});
	}

	// ---- the little view tilt when u strafe with a gun ----
	private static final float TILT_DEGREES = 1.5F;   // how far it tilts at full strafe, keep it small
	private static float tiltTarget, tilt;
	private static long tiltNanos = System.nanoTime();

	// called once a frame (CameraMixin). gives the tilt in degrees, positive = leaning left
	public static float viewTilt() {
		long now = System.nanoTime();
		float seconds = Math.min((now - tiltNanos) / 1e9f, 0.1f);
		tiltNanos = now;
		float want = holdingGun() ? tiltTarget : 0f;
		tilt += (want - tilt) * (1f - (float) Math.exp(-seconds * 9f));
		return Math.abs(tilt) < 0.001f ? 0f : tilt;
	}

	public static boolean holdingGun() {
		Minecraft client = Minecraft.getInstance();
		return client.player != null && client.player.getMainHandItem().getItem() instanceof GunItem;
	}

	// minecraft calls this (through MinecraftMixin) when u left click
	// gives true if ur holding a gun so minecraft skips its normal punch
	public static boolean attackPressed() {
		if (!holdingGun()) return false;
		Minecraft client = Minecraft.getInstance();
		ItemStack stack = client.player.getMainHandItem();
		GunItem gun = (GunItem) stack.getItem();
		if (!ViewmodelAnimator.isIdle()) return true;
		if (GunItem.ammo(stack) <= 0) {
			client.player.playSound(GunSounds.DRY_FIRE, 0.8F, 1.0F);   // click, its empty
			return true;
		}
		// a lever gun works its action after the shot (with the sound of it), guns with no cycle clip just skip it
		Viewmodel viewmodel = Viewmodels.get(gun.viewmodel());
		boolean cycles = viewmodel != null && viewmodel.clips.containsKey("cycle");
		ViewmodelAnimator.play("fire", "idle", () -> {
			if (!cycles) return;
			ViewmodelAnimator.play("cycle", "idle");
			if (client.player != null) client.player.playSound(GunSounds.LEVER, 0.8F, 1.1F);
		});
		boolean aimed = ViewmodelAnimator.aimAmount() > 0.5F;
		ClientPlayNetworking.send(new GunActionPayload(aimed ? GunActionPayload.FIRE_AIMED : GunActionPayload.FIRE));
		return true;
	}

	private static int justReloaded;   // ticks left where a gun that just got reloaded doesnt count as empty

	private static void startReload(GunItem gun, int ammo) {
		int capacity = gun.stats().capacity();
		if (ammo >= capacity) return;
		if (gun.stats().reloadStep() >= capacity) {
			// loads all the way in 1 clip
			ViewmodelAnimator.play("reload", "idle", () -> {
				justReloaded = 10;
				ViewmodelAnimator.setSpent(false);
				ClientPlayNetworking.send(new GunActionPayload(GunActionPayload.RELOAD));
			});
		} else {
			loaded = ammo;
			ViewmodelAnimator.play("reload_start", "idle", () -> insertShell(capacity));
		}
	}

	// plays shell_insert again and again till the gun is full then reload_end
	private static void insertShell(int capacity) {
		ViewmodelAnimator.play("shell_insert", "idle", () -> {
			ClientPlayNetworking.send(new GunActionPayload(GunActionPayload.RELOAD));
			loaded++;
			if (loaded < capacity) insertShell(capacity);
			else ViewmodelAnimator.play("reload_end", "idle");
		});
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
