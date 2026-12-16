package com.justys.mygirlfriendsmod.client.viewmodel;

import java.util.HashMap;
import java.util.Map;

// what gun animation every OTHER player is playing rn, so u see them fire, reload, inspect and
// all that in third person. the server tells us when one starts (GunAnimPayload) and we time it
// ourselves from then. ur own player doesnt use this, thats ViewmodelAnimator
public final class RemoteGunAnims {
	private RemoteGunAnims() {}

	private record Playing(String gun, String clip, long startNanos) {}

	private static final Map<Integer, Playing> PLAYING = new HashMap<>();

	public static void start(int entity, String gun, String clip) {
		if (PLAYING.size() > 512) PLAYING.clear();   // people who left a long time ago
		PLAYING.put(entity, new Playing(gun, clip, System.nanoTime()));
	}

	public static void clear() {
		PLAYING.clear();
	}

	// the gun that player is putting down rn, null if they arent. while its going down its still
	// the one to draw even tho they already hold something else
	public static String puttingDown(int entity) {
		Playing playing = PLAYING.get(entity);
		if (playing == null || !playing.clip().equals("unequip")) return null;
		Viewmodel viewmodel = Viewmodels.get(playing.gun());
		Viewmodel.Clip clip = viewmodel == null ? null : viewmodel.clips.get("unequip");
		if (clip == null || (System.nanoTime() - playing.startNanos()) / 1e9f >= clip.length()) return null;
		return playing.gun();
	}

	// the pose that player has rn with this gun. when their clip is done (or they never played one,
	// or its for a different gun) its the first frame of idle
	public static float[] pose(int entity, String gun, Viewmodel viewmodel) {
		Viewmodel.Clip idle = viewmodel.clips.get("idle");
		float[] still = idle != null && idle.frames().length > 0 ? idle.frames()[0] : null;
		Playing playing = PLAYING.get(entity);
		if (playing == null || !playing.gun().equals(gun) || playing.clip().equals("idle")) return still;
		Viewmodel.Clip clip = viewmodel.clips.get(playing.clip());
		float time = (System.nanoTime() - playing.startNanos()) / 1e9f;
		if (clip == null || clip.frames().length == 0 || time >= clip.length()) return still;
		return ViewmodelAnimator.sampleAt(viewmodel, clip, time);
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
