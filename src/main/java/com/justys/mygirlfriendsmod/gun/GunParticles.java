package com.justys.mygirlfriendsmod.gun;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

// the guns own particles. the smoke and flash pictures are cut from the unity labs flipbooks
// (tools/vfx/cut_flipbooks.py), how they move and fade is in client/GunParticle
// the bullet holes are from the actionvfx photos (tools/vfx/make_bullet_holes.py), client/BulletHoleParticle draws them
public final class GunParticles {
	private GunParticles() {}

	// the fireball at the muzzle, its gone in a few ticks
	public static final SimpleParticleType FLASH = register("gun_flash");
	// the big cloud that bursts out and fades
	public static final SimpleParticleType SMOKE = register("gun_smoke");
	// thin smoke that hangs around after
	public static final SimpleParticleType WISP = register("gun_wisp");

	// the very first puff of smoke, it stays on the muzzle for a moment before it drifts off
	public static final SimpleParticleType MUZZLE_SMOKE = register("gun_muzzle_smoke");

	// bullet holes, one kind for each sort of block so the hole matches what got hit
	public static final SimpleParticleType HOLE_STONE = register("gun_hole_stone");
	public static final SimpleParticleType HOLE_WOOD = register("gun_hole_wood");
	public static final SimpleParticleType HOLE_METAL = register("gun_hole_metal");
	public static final SimpleParticleType HOLE_GLASS = register("gun_hole_glass");

	// blood: the drops that fly off something that got shot, and the stains they leave where they
	// land (a puddle on the floor, a burst with drips on a wall, a streaky splash if it skidded).
	// client/BloodParticle draws them
	// BLOOD_BURST is the only one the server sends (the pop at the wound), the client makes the
	// mist, drops, ropes and splashes off it by itself
	public static final SimpleParticleType BLOOD_BURST = register("blood_burst");
	public static final SimpleParticleType BLOOD_MIST = register("blood_mist");
	public static final SimpleParticleType BLOOD_SPURT = register("blood_spurt");
	public static final SimpleParticleType BLOOD_CROWN = register("blood_crown");
	public static final SimpleParticleType BLOOD_DROP = register("blood_drop");
	// chunks of meat, brain and bone that fly off a body (client/Gore decides when)
	public static final SimpleParticleType BLOOD_GIB = register("blood_gib");
	public static final SimpleParticleType BLOOD_PUDDLE = register("blood_puddle");
	public static final SimpleParticleType BLOOD_DRIP = register("blood_drip");
	public static final SimpleParticleType BLOOD_SPLASH = register("blood_splash");

	private static SimpleParticleType register(String name) {
		return Registry.register(BuiltInRegistries.PARTICLE_TYPE, MyGirlfriendsMod.id(name), FabricParticleTypes.simple(true));
	}

	public static void initialize() {
		// just makes this class load so the particles above get registered
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
