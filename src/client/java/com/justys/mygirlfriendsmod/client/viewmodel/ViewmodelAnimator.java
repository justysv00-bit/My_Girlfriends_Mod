package com.justys.mygirlfriendsmod.client.viewmodel;

import java.util.function.BiConsumer;
import java.util.Set;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

// picks which clip the gun ur holding is playing and how far into it we are
// clips run on real time so they look the same on any fps
public final class ViewmodelAnimator {
	private ViewmodelAnimator() {}

	private static String gun = "";
	private static String clip = "idle";
	private static String next = "idle";
	private static long startNanos;
	private static Runnable onFinish;   // runs once when the clip thats playing ends
	private static int plays;           // goes up every time a clip starts
	private static int slot = -1;

	// gets called every tick with the gun in ur hand ("" if theres none). pulling a gun out plays its equip clip
	// (the hotbar slot is here so swapping to another gun of the same kind still counts as a new gun)
	//
	// switching off a gun plays its put down clip (unequip) first. while thats playing the old gun
	// is still the one on screen and whatever u switched to waits (leaving = true)
	public static void hold(String heldGun, int heldSlot) {
		if (leaving) {
			waitingGun = heldGun;
			waitingSlot = heldSlot;
			return;
		}
		if (heldGun.equals(gun) && heldSlot == slot) return;
		Viewmodel old = gun.isEmpty() ? null : Viewmodels.get(gun);
		if (old != null && old.clips.containsKey("unequip")) {
			leaving = true;
			waitingGun = heldGun;
			waitingSlot = heldSlot;
			play("unequip", "idle", () -> {
				leaving = false;
				swap(waitingGun, waitingSlot);
			});
			return;
		}
		swap(heldGun, heldSlot);
	}

	private static boolean leaving;
	private static String waitingGun = "";
	private static int waitingSlot = -1;

	private static void swap(String newGun, int newSlot) {
		gun = newGun;
		slot = newSlot;
		onFinish = null;
		if (!gun.isEmpty()) play("equip", "idle");
	}

	// no player (left the world and stuff): forget everything right away, no put down clip
	public static void reset() {
		leaving = false;
		gun = "";
		slot = -1;
		onFinish = null;
	}

	// the gun thats on screen rn ("" if none). while a gun is getting put down its still that one
	public static String shownGun() {
		return gun;
	}

	public static boolean isLeaving() {
		return leaving;
	}

	// ---- aiming down the sights ----
	private static boolean aiming;      // is the aim button held (and the gun isnt busy reloading or something)
	private static float aim;           // 0 = normal hold, 1 = all the way on the sights
	private static long aimNanos = System.nanoTime();

	public static void setAiming(boolean wantAim) {
		aiming = wantAim;
	}

	// gets called once every frame (CameraMixin), slides the aim amount toward where it should be
	public static void updateAim() {
		long now = System.nanoTime();
		float seconds = Math.min((now - aimNanos) / 1e9f, 0.1f);
		aimNanos = now;
		aim += ((aiming ? 1f : 0f) - aim) * (1f - (float) Math.exp(-seconds * 16f));
		if (aim < 0.001f && !aiming) aim = 0f;
	}

	// 0 to 1 with a smooth start and end
	public static float aimAmount() {
		return aim * aim * (3f - 2f * aim);
	}

	// ---- the idle sway only when ur moving ----
	// standing still the gun doesnt move at all (it holds the first frame of idle). walking plays
	// the idle clip, a bit bigger than it was animated, and sprinting plays the same clip faster
	private static final float SWAY = 1.0F;        // how much bigger the idle movement is while moving (1 = as animated)
	private static final float RUN_SPEED = 1.6F;   // how much faster idle plays when sprinting

	private static boolean moving, sprinting;
	private static float moveAmount;               // 0 = standing, 1 = moving, slides between so it doesnt snap
	private static float idleTime;                 // how far into the idle clip we are, only goes up while moving
	private static long idleNanos = System.nanoTime();

	public static void setMoving(boolean isMoving, boolean isSprinting) {
		moving = isMoving;
		sprinting = isSprinting;
	}

	// ---- the walk and run sway ----
	// the idle clips barely move (the pistols doesnt move at all, the rifles is a tiny arm drift
	// that sits still for the last third of the loop, thats why it looked like it stopped and
	// started). so the sway when u walk is made here instead: the gun and both arms swing side to
	// side and dip twice per swing like footsteps, with a little roll. its a pure loop so it never
	// stops or jumps, it only fades out when u stop moving. sprinting swings faster and bigger.
	// it goes on top of whatever clip is playing so u still sway if u reload while walking
	private static final float STEP_TIME = 0.95F;     // seconds for one full left right swing when walking
	private static final float SWING_SIDE = 0.022F;   // how far it swings left and right, in blocks
	private static final float SWING_DIP = 0.012F;    // how far it dips down on every step
	private static final float SWING_ROLL = 2.2F;     // how much the gun rolls with the swing, degrees
	private static final float SWING_TURN = 1.0F;     // how much it turns left and right with the swing, degrees
	private static final float RUN_BIGGER = 1.5F;     // how much bigger all of that is when sprinting
	private static float runAmount;                   // 0 = walking, 1 = sprinting, slides between

	private static void walkSway(Viewmodel viewmodel, float[] pose) {
		float amount = moveAmount * (1f + (RUN_BIGGER - 1f) * runAmount) * (1f - 0.8f * aimAmount());
		if (amount < 0.001f) return;
		int handle = viewmodel.bones.indexOf("Handle"), camera = viewmodel.bones.indexOf("Camera");
		if (handle < 0) return;
		double phase = idleTime / STEP_TIME * Math.PI * 2;
		float side = (float) Math.sin(phase), dip = (float) (1 - Math.cos(phase * 2)) * 0.5f;
		Quaternionf turn = new Quaternionf()
				.rotateY((float) Math.toRadians(-SWING_TURN * side * amount))
				.rotateZ((float) Math.toRadians(-SWING_ROLL * side * amount));
		float moveX = SWING_SIDE * side * amount, moveY = -SWING_DIP * dip * amount;
		// everything swings together around the grip so the hands stay on the gun
		int h = handle * Viewmodel.STRIDE;
		float px = pose[h], py = pose[h + 1], pz = pose[h + 2];
		Vector3f point = new Vector3f();
		Quaternionf rotation = new Quaternionf();
		for (int b = 0; b < viewmodel.bones.size(); b++) {
			if (b == camera) continue;
			int i = b * Viewmodel.STRIDE;
			turn.transform(point.set(pose[i] - px, pose[i + 1] - py, pose[i + 2] - pz));
			pose[i] = px + point.x + moveX;
			pose[i + 1] = py + point.y + moveY;
			pose[i + 2] = pz + point.z;
			turn.mul(rotation.set(pose[i + 3], pose[i + 4], pose[i + 5], pose[i + 6]), rotation);
			pose[i + 3] = rotation.x;
			pose[i + 4] = rotation.y;
			pose[i + 5] = rotation.z;
			pose[i + 6] = rotation.w;
		}
	}

	private static void updateIdle() {
		long now = System.nanoTime();
		float seconds = Math.min((now - idleNanos) / 1e9f, 0.1f);
		idleNanos = now;
		moveAmount += ((moving ? 1f : 0f) - moveAmount) * (1f - (float) Math.exp(-seconds * 7f));
		if (moveAmount < 0.001f && !moving) moveAmount = 0f;
		runAmount += ((moving && sprinting ? 1f : 0f) - runAmount) * (1f - (float) Math.exp(-seconds * 5f));
		// the clock speeds up smooth when u start sprinting so the swing doesnt jump
		if (moving) idleTime += seconds * (1f + (RUN_SPEED - 1f) * runAmount);
	}

	// pushes the idle pose away from (or back onto) idles first frame: 0 = dead still, 1 = as animated, more = bigger
	private static void scaleIdle(float[] pose, float[] still, float amount) {
		for (int i = 0; i < pose.length; i += Viewmodel.STRIDE) {
			for (int k = 0; k < 3; k++) pose[i + k] = still[i + k] + (pose[i + k] - still[i + k]) * amount;
			float dot = pose[i + 3] * still[i + 3] + pose[i + 4] * still[i + 4] + pose[i + 5] * still[i + 5] + pose[i + 6] * still[i + 6];
			float sign = dot < 0 ? -1 : 1, lengthSquared = 0;
			for (int k = 3; k < 7; k++) {
				pose[i + k] = still[i + k] + (sign * pose[i + k] - still[i + k]) * amount;
				lengthSquared += pose[i + k] * pose[i + k];
			}
			float inverse = lengthSquared > 0 ? (float) (1 / Math.sqrt(lengthSquared)) : 1;
			for (int k = 3; k < 7; k++) pose[i + k] *= inverse;
		}
	}

	// ---- the hammer staying down after a shot ----
	private static boolean spent;       // true when the gun in ur hand is empty

	public static void setSpent(boolean isSpent) {
		spent = isSpent;
	}

	// these follow the animation always, every other bone is a part of the gun (hammer, pan, ramrod...)
	private static final Set<String> NOT_PARTS = Set.of("Root", "Handle", "LeftArm", "RightArm", "Camera");

	// an empty gun keeps its parts how the fire clip left them (hammer down, pan open) in idle,
	// equip and inspect, till its reloaded. the parts still move with the gun, they just keep
	// the pose they had on the last frame of fire compared to the gun
	private static void keepFired(Viewmodel viewmodel, float[] pose) {
		Viewmodel.Clip fire = viewmodel.clips.get("fire");
		int handle = viewmodel.bones.indexOf("Handle");
		if (fire == null || fire.frames().length == 0 || handle < 0) return;
		float[] end = fire.frames()[fire.frames().length - 1];
		Matrix4f gun = matrix(pose, handle).mul(matrix(end, handle).invert());
		Vector3f spot = new Vector3f();
		Quaternionf turn = new Quaternionf();
		for (int b = 0; b < viewmodel.bones.size(); b++) {
			int i = b * Viewmodel.STRIDE;
			if (NOT_PARTS.contains(viewmodel.bones.get(b)) || end[i + 7] < 0.001f || pose[i + 7] < 0.001f) continue;
			Matrix4f part = new Matrix4f(gun).mul(matrix(end, b));
			part.getTranslation(spot);
			part.getUnnormalizedRotation(turn);
			pose[i] = spot.x;
			pose[i + 1] = spot.y;
			pose[i + 2] = spot.z;
			pose[i + 3] = turn.x;
			pose[i + 4] = turn.y;
			pose[i + 5] = turn.z;
			pose[i + 6] = turn.w;
		}
	}

	private static Matrix4f matrix(float[] pose, int bone) {
		int i = bone * Viewmodel.STRIDE;
		return new Matrix4f().translationRotateScale(pose[i], pose[i + 1], pose[i + 2], pose[i + 3], pose[i + 4], pose[i + 5], pose[i + 6], pose[i + 7]);
	}

	// the name of the clip thats playing rn
	public static String current() {
		return clip;
	}

	public static boolean isIdle() {
		return clip.equals("idle");
	}

	// play a clip from the start then go to another one after (usually idle)
	public static void play(String name, String then) {
		play(name, then, null);
	}

	// same but whenDone runs when the clip ends (it doesnt run if another clip cuts it off)
	// if whenDone starts a clip itself that one plays instead of "then"
	public static void play(String name, String then, Runnable whenDone) {
		clip = name;
		next = then;
		onFinish = whenDone;
		plays++;
		startNanos = System.nanoTime();
		if (onPlay != null && !gun.isEmpty()) onPlay.accept(gun, name);
	}

	// gets told (gun, clip) every time a clip starts. GunClient uses it to tell the server so other
	// players see the animation too
	public static BiConsumer<String, String> onPlay;

	// the pose right now: STRIDE numbers per bone, blended between the 2 closest frames
	// gives null if the viewmodel has no clip to play
	public static float[] sample(Viewmodel viewmodel) {
		updateIdle();
		Viewmodel.Clip current = viewmodel.clips.get(clip);
		float time = (System.nanoTime() - startNanos) / 1e9f;
		// a clip thats done (or doesnt exist) hands over to the next one
		for (int guard = 0; guard < 16 && (current == null || (!current.loop() && time >= current.length())); guard++) {
			Runnable done = onFinish;
			onFinish = null;
			int before = plays;
			if (done != null) done.run();
			if (plays == before) {
				if (clip.equals("idle") && current != null) {   // an idle that doesnt loop just holds its last frame
					time = current.length();
					break;
				}
				play(next, "idle");
			}
			current = viewmodel.clips.get(clip);
			time = 0;
		}
		if (current == null || current.frames().length == 0) return null;

		float[][] frames = current.frames();
		boolean idle = clip.equals("idle");
		if (idle && current.loop()) time = idleTime;   // idle runs on its own clock that stops when u stop
		if (current.loop() && current.length() > 0) time %= current.length();
		float[] out = sampleAt(viewmodel, current, time);
		if (idle) scaleIdle(out, frames[0], moveAmount * SWAY);
		walkSway(viewmodel, out);
		if (spent && !clip.equals("fire") && !clip.startsWith("reload")) keepFired(viewmodel, out);
		return out;
	}

	// the pose of a clip at a time (seconds), blended between the 2 closest frames
	public static float[] sampleAt(Viewmodel viewmodel, Viewmodel.Clip current, float time) {
		float[][] frames = current.frames();
		float position = Math.max(0, Math.min(time * viewmodel.fps, frames.length - 1));
		int index = (int) position;
		float blend = position - index;
		float[] a = frames[index], b = frames[Math.min(index + 1, frames.length - 1)];
		float[] out = new float[a.length];
		for (int i = 0; i < a.length; i += Viewmodel.STRIDE) {
			for (int k = 0; k < 3; k++) out[i + k] = a[i + k] + (b[i + k] - a[i + k]) * blend;
			// rotation: blend the quaternions the short way around then normalize
			float dot = a[i + 3] * b[i + 3] + a[i + 4] * b[i + 4] + a[i + 5] * b[i + 5] + a[i + 6] * b[i + 6];
			float sign = dot < 0 ? -1 : 1, lengthSquared = 0;
			for (int k = 3; k < 7; k++) {
				out[i + k] = a[i + k] + (sign * b[i + k] - a[i + k]) * blend;
				lengthSquared += out[i + k] * out[i + k];
			}
			float inverse = lengthSquared > 0 ? (float) (1 / Math.sqrt(lengthSquared)) : 1;
			for (int k = 3; k < 7; k++) out[i + k] *= inverse;
			out[i + 7] = a[i + 7] + (b[i + 7] - a[i + 7]) * blend;
		}
		return out;
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
