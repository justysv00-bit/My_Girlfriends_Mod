package com.justys.mygirlfriendsmod.gun;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

// the guns sounds. the files are made by tools/sfx/convert_sounds.py and listed in sounds.json
// every sound has a few variations and the game picks one at random
public final class GunSounds {
	private GunSounds() {}

	public static final SoundEvent SHOTGUN_FIRE = register("gun.shotgun_fire");
	public static final SoundEvent RIFLE_FIRE = register("gun.rifle_fire");
	public static final SoundEvent PISTOL_FIRE = register("gun.pistol_fire");
	public static final SoundEvent DRY_FIRE = register("gun.dry_fire");       // click, its empty
	public static final SoundEvent SHELL_LOAD = register("gun.shell_load");   // a shell going in
	public static final SoundEvent LEVER = register("gun.lever");             // working the action
	public static final SoundEvent HIT_WALL = register("gun.hit_wall");       // a bullet hitting a block
	public static final SoundEvent HIT_METAL = register("gun.hit_metal");     // a bullet hitting metal

	private static SoundEvent register(String name) {
		Identifier id = MyGirlfriendsMod.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void initialize() {
		// just makes this class load so the sounds above get registered
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
