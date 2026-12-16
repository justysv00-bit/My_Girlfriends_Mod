package com.justys.mygirlfriendsmod.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.List;

// a ragdoll: a body that falls for real instead of playing the tip over animation.
// its points (top of the head, neck, pelvis, 2 shoulders, 2 hands, 2 hips, 2 feet) joined by
// sticks that keep their length. every tick each point keeps moving the way it was going, gravity
// pulls it down, the sticks pull the points back to the right distance, and blocks stop them.
// thats all it is, the falling over / crumpling / sliding down stairs comes out of that by itself.
// minecraft arms and legs dont bend so theres no elbows or knees, each one is 1 stick.
// then when the body gets drawn the head, body, arms and legs get put where the points are.
//
// its not just a limp doll tho: while its got "balance" left it has MUSCLES (muscles() below).
// its feet stay planted, its legs hold its hips up, its back tries to stay straight, and when a
// hit shoves it off its feet it takes steps to catch itself, arms out. so a shot that doesnt kill
// makes it stumble back and get its feet under it again, a shot that kills makes it stagger a few
// steps while its legs give out and THEN drop, and something on the floor pushes its hips up
// first and then straightens up when it gets back on its feet
//
// bits can come OFF: the head, an arm or a leg gets its own loose end point instead of being
// stuck to the neck / shoulder / hip, so it flies off and lands by itself. sometimes its still
// hanging on by a rope of guts, which is a little chain of points between the 2 ends
// (this is for mobs shaped like a person. everything else uses Tumble at the bottom of this file)
public final class Ragdoll {
	public static final int HEAD = 0, NECK = 1, PELVIS = 2, R_SHOULDER = 3, L_SHOULDER = 4, R_HAND = 5, L_HAND = 6,
			R_HIP = 7, L_HIP = 8, R_FOOT = 9, L_FOOT = 10, POINTS = 16;

	// where every point is on a body standing normal, in the models own pixels
	// (x = toward its left arm, y = DOWN from the neck, 24 is the floor)
	private static final float[][] REST = {
			{0, -8, 0}, {0, 0, 0}, {0, 12, 0}, {-5, 2, 0}, {5, 2, 0}, {-5, 12, 0}, {5, 12, 0},
			{-1.9F, 12, 0}, {1.9F, 12, 0}, {-1.9F, 24, 0}, {1.9F, 24, 0}};

	// the sticks that make the chest + hips 1 stiff piece
	private static final int[][] STICKS = {
			{NECK, PELVIS}, {NECK, R_SHOULDER}, {NECK, L_SHOULDER}, {R_SHOULDER, L_SHOULDER}, {R_SHOULDER, PELVIS}, {L_SHOULDER, PELVIS},
			{PELVIS, R_HIP}, {PELVIS, L_HIP}, {R_HIP, L_HIP}, {NECK, R_HIP}, {NECK, L_HIP},
			{R_SHOULDER, R_HIP}, {L_SHOULDER, L_HIP}, {R_SHOULDER, L_HIP}, {L_SHOULDER, R_HIP}};
	private static final float[] LENGTH = new float[STICKS.length];

	// the bits that hang off it, same numbers as Gore: 0 head, (1 is the body), 2 right arm, 3 left arm, 4 right leg, 5 left leg
	// JOINT = the point its stuck to, END = its far end, LOOSE = its own near end for when its come off
	private static final int[] JOINT = {NECK, -1, R_SHOULDER, L_SHOULDER, R_HIP, L_HIP}, END = {HEAD, -1, R_HAND, L_HAND, R_FOOT, L_FOOT},
			LOOSE = {11, -1, 12, 13, 14, 15};
	private static final float[] LONG = {8 / 16F, 0, 10 / 16F, 10 / 16F, 12 / 16F, 12 / 16F};
	// these cant get CLOSER than this (pixels): stops the neck and the legs folding all the way over.
	// the last 2 numbers are the bits it only counts for while theyre still on
	private static final int[][] APART = {{HEAD, PELVIS, 15, 0, 0}, {R_FOOT, NECK, 17, 4, 4}, {L_FOOT, NECK, 17, 5, 5}, {R_FOOT, L_FOOT, 3, 4, 5},
			{R_HAND, PELVIS, 4, 2, 2}, {L_HAND, PELVIS, 4, 3, 3}};

	static {
		for (int i = 0; i < STICKS.length; i++) {
			float[] a = REST[STICKS[i][0]], b = REST[STICKS[i][1]];
			LENGTH[i] = (float) Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2])) / 16F;
		}
	}

	static final double GRAVITY = 0.05, AIR = 0.98, SLIDE = 0.55;
	static final double THICK = 0.1, UNDER = 0.125;   // every point is a little box: this wide each way, this far under it

	// which points belong to which bit of the body
	private static final int[][] OF_PART = {{HEAD, NECK}, {NECK, PELVIS, R_SHOULDER, L_SHOULDER}, {R_SHOULDER, R_HAND}, {L_SHOULDER, L_HAND},
			{R_HIP, R_FOOT}, {L_HIP, L_FOOT}};

	// the guts a bit can hang by
	public static final int ROPE = 6;                          // loose points in the middle of a rope
	private static final double ROPE_PIECE = 0.19;             // how long each piece of it is. 7 pieces = how far the bit can get
	private static final double ROPE_LONG = ROPE_PIECE * (ROPE + 1);

	private final double[] x = new double[POINTS], y = new double[POINTS], z = new double[POINTS];
	private final double[] ox = new double[POINTS], oy = new double[POINTS], oz = new double[POINTS];
	// where every point was at the start of this tick, just for drawing it smooth in between ticks.
	// (ox oy oz cant be used for that: a shove changes them to get the point moving, and the body
	// got drawn jumping backwards for a frame every time it got shot)
	private final double[] drawX = new double[POINTS], drawY = new double[POINTS], drawZ = new double[POINTS];
	// a dead body thats stopped moving goes to sleep: nothing gets worked out till something shoves it,
	// so it lies dead still and doesnt twitch
	public boolean canSleep;
	private boolean asleep;
	private int still;
	public final boolean[] off = new boolean[6], roped = new boolean[6];
	private final double[][][] rope = new double[6][ROPE][6];   // every rope point: x y z then where it was
	public int age;
	public float fade = 1F;    // 1 = all ragdoll, going down to 0 while it gets back up
	// the muscles
	public float balance;      // 1 = on its feet and fighting to stay there, 0 = limp
	public float give;         // how much balance it loses every tick (its dying, or its leg got shot out)
	public boolean mayFall;    // if it runs out of steps: true = it goes down, false = it gets its feet back
	public boolean rising;     // getting up off the floor: no stepping, the feet just go under it
	public float rise;         // how far thru getting up it is, 0 to 1
	public boolean homing;     // its got its balance back: walking its feet back under where the mob really is
	private double homeX, homeZ;
	public int mostSteps = 5;
	private int steps, stepFoot = -1, stepAge;
	private final double[] plantX = new double[2], plantZ = new double[2], stepX = new double[2], stepZ = new double[2];
	private double floor, leftX, leftZ;      // the floor its standing on, and which way its left is
	// the last place everything was drawn, in the models pixels (Gore draws the cut ends and guts from these)
	public final float[][] drawn = new float[POINTS][3];
	public final float[][][] drawnRope = new float[6][ROPE + 2][3];

	public Ragdoll(LivingEntity body) {
		Vec3 at = body.position(), moving = body.getDeltaMovement();
		double turn = Math.toRadians(180 - body.yBodyRot), cos = Math.cos(turn), sin = Math.sin(turn);
		for (int i = 0; i < REST.length; i++) {
			// the same way minecraft puts a model in the world: flipped, lifted 1.501, turned to face where the body faces
			double lx = -REST[i][0] / 16.0, ly = 1.501 - REST[i][1] / 16.0, lz = REST[i][2] / 16.0;
			this.x[i] = at.x + lx * cos + lz * sin;
			this.y[i] = at.y + ly + UNDER;      // lifted a hair so the feet dont start inside the floor
			this.z[i] = at.z - lx * sin + lz * cos;
			// it keeps going the way the body was going
			this.ox[i] = this.x[i] - moving.x;
			this.oy[i] = this.y[i] - Math.max(-0.3, Math.min(0.3, moving.y));
			this.oz[i] = this.z[i] - moving.z;
			this.drawX[i] = this.x[i];
			this.drawY[i] = this.y[i];
			this.drawZ[i] = this.z[i];
		}
		this.anchor(body);
	}

	// where its feet belong: under the body, 1 each side
	public void anchor(LivingEntity body) {
		double turn = Math.toRadians(180 - body.yBodyRot);
		this.leftX = -Math.cos(turn);
		this.leftZ = Math.sin(turn);
		this.floor = body.getY() + UNDER;
		this.homeX = body.getX();
		this.homeZ = body.getZ();
		for (int f = 0; f < 2; f++) {
			double out = (f == 0 ? -1 : 1) * 1.9 / 16;
			this.plantX[f] = body.getX() + this.leftX * out;
			this.plantZ[f] = body.getZ() + this.leftZ * out;
		}
	}

	// the mob itself moved (knocked back, pushed, on a conveyor...): the whole ragdoll goes with it
	public void carry(double dx, double dy, double dz) {
		for (int i = 0; i < POINTS; i++) {
			this.x[i] += dx;
			this.y[i] += dy;
			this.z[i] += dz;
			this.ox[i] += dx;
			this.oy[i] += dy;
			this.oz[i] += dz;
			this.drawX[i] += dx;
			this.drawY[i] += dy;
			this.drawZ[i] += dz;
		}
		for (int f = 0; f < 2; f++) {
			this.plantX[f] += dx;
			this.plantZ[f] += dz;
			this.stepX[f] += dx;
			this.stepZ[f] += dz;
		}
		this.floor += dy;
	}

	// a mob thats on the floor but still alive: the server says where the mob really is, so its
	// body isnt allowed to get further than "most" from there. past that the whole lot gets pulled back
	public void leash(double x, double z, double most) {
		double dx = this.x[PELVIS] - x, dz = this.z[PELVIS] - z, far = Math.sqrt(dx * dx + dz * dz);
		if (far <= most) return;
		double back = (far - most) * 0.35 / far;
		this.carry(-dx * back, 0, -dz * back);
	}

	// where the body is: its hips, down on whatever its lowest bit is resting on
	public Vec3 spot() {
		double low = Double.MAX_VALUE;
		for (int i = 0; i < REST.length; i++) low = Math.min(low, this.y[i]);
		return new Vec3(this.x[PELVIS], low - UNDER, this.z[PELVIS]);
	}

	// a player is walking thru it: every bit of the body thats inside the players box gets shoved
	// out of the way and takes some of the players speed, so u can kick a body along the floor.
	// cx cz = the middle of the player, vx vz = how fast the player is going
	public void pushedBy(AABB box, double cx, double cz, double vx, double vz) {
		for (int i = 0; i < POINTS; i++) {
			if (i >= REST.length && !this.off[i == 11 ? 0 : i - 10]) continue;
			if (!box.contains(this.x[i], this.y[i], this.z[i])) continue;
			double dx = this.x[i] - cx, dz = this.z[i] - cz, far = Math.sqrt(dx * dx + dz * dz);
			if (far < 1.0E-3) {
				dx = 1;
				dz = 0;
				far = 1;
			}
			this.x[i] += dx / far * 0.05;
			this.z[i] += dz / far * 0.05;
			this.ox[i] -= vx * 0.45;
			this.oy[i] -= 0.02;
			this.oz[i] -= vz * 0.45;
		}
	}

	// a bullet from "from" going "way" (length 1) for "reach" blocks: does it go thru this body.
	// gives how far along the line it hits (-1 = it misses) and puts which bit of the body in part[0].
	// every point of the ragdoll and the middle of every limb is a ball, the line has to pass thru 1
	public double shotBy(Vec3 from, Vec3 way, double reach, int[] part) {
		double best = -1;
		for (int p = 0; p < 6; p++) {
			int a = p == 1 ? NECK : this.root(p), b = p == 1 ? PELVIS : END[p];
			for (int k = 0; k <= 2; k++) {
				double px = this.x[a] + (this.x[b] - this.x[a]) * k / 2, py = this.y[a] + (this.y[b] - this.y[a]) * k / 2, pz = this.z[a] + (this.z[b] - this.z[a]) * k / 2;
				double along = (px - from.x) * way.x + (py - from.y) * way.y + (pz - from.z) * way.z;
				if (along < 0 || along > reach) continue;
				double dx = from.x + way.x * along - px, dy = from.y + way.y * along - py, dz = from.z + way.z * along - pz;
				double fat = p <= 1 ? 0.3 : 0.2;
				if (dx * dx + dy * dy + dz * dz > fat * fat || (best >= 0 && along >= best)) continue;
				best = along;
				part[0] = p;
			}
		}
		return best;
	}

	// from 0 to 1 as "at" goes from "low" to "high", easing in and out
	private static double ease(double low, double high, double at) {
		double t = Math.max(0, Math.min(1, (at - low) / (high - low)));
		return t * t * (3 - 2 * t);
	}

	// move a point without giving it any speed (a muscle holding it, not a shove)
	private void hold(int i, double tx, double ty, double tz, double much) {
		double dx = (tx - this.x[i]) * much, dy = (ty - this.y[i]) * much, dz = (tz - this.z[i]) * much;
		this.x[i] += dx;
		this.y[i] += dy;
		this.z[i] += dz;
		this.ox[i] += dx;
		this.oy[i] += dy;
		this.oz[i] += dz;
	}

	// what its muscles do every tick while its got any balance left
	private void muscles(RandomSource random) {
		float b = Math.min(1F, this.balance);
		if (b <= 0F) return;
		// a leg thats gone cant hold anything up
		if (this.off[4] || this.off[5]) {
			this.balance = 0F;
			return;
		}
		// it isnt flying around like a limp thing: the body soaks the shove up
		for (int i = 0; i < REST.length; i++) {
			boolean arm = i == R_HAND || i == L_HAND;
			double keep = 1 - (arm ? 0.1 : 0.22) * b, keepY = 1 - (arm ? 0.1 : 0.7) * b;
			this.ox[i] = this.x[i] - (this.x[i] - this.ox[i]) * keep;
			this.oy[i] = this.y[i] - (this.y[i] - this.oy[i]) * keepY;
			this.oz[i] = this.z[i] - (this.z[i] - this.oz[i]) * keep;
		}
		// feet: planted where they are, or swinging thru a step
		for (int f = 0; f < 2; f++) {
			int foot = f == 0 ? R_FOOT : L_FOOT;
			if (f == this.stepFoot) {
				// a step takes 5 ticks and eases in and out so the foot doesnt teleport
				this.stepAge++;
				double t = ease(0, 5, this.stepAge);
				this.hold(foot, this.stepX[f] + (this.plantX[f] - this.stepX[f]) * t, this.floor + Math.sin(Math.PI * t) * 0.14, this.stepZ[f] + (this.plantZ[f] - this.stepZ[f]) * t, 1);
				if (this.stepAge >= 5) this.stepFoot = -1;
			} else {
				// getting up or walking back: the feet shuffle over to where they belong, they dont jump there
				this.hold(foot, this.plantX[f], this.floor, this.plantZ[f], this.rising ? 0.12 + 0.3 * this.rise : this.homing ? 0.3 * b : b);
			}
		}
		// legs hold the hips up, the back holds the chest up over the hips, the neck holds the head up.
		// the back only kicks in once the hips are most of the way up (getting off the floor: bum first)
		double back = Math.max(0, b * 1.6 - 0.6), legs = b;
		if (this.rising) {
			// GETTING UP, in this order: it squirms about on the floor, gets its hands under it and
			// pushes its hips up, then its back comes up swaying side to side, then its stood up.
			// the squirm and sway get smaller the further up it is
			legs = ease(0.15, 0.7, this.rise);
			back = ease(0.5, 1.0, this.rise);
			double sway = Math.sin(this.age * 0.75) * 0.1 * (1 - this.rise * 0.8);
			for (int i : new int[] {PELVIS, R_HIP, L_HIP}) this.hold(i, this.x[i] + this.leftX * sway, this.y[i], this.z[i] + this.leftZ * sway, 0.5);
			for (int i : new int[] {NECK, R_SHOULDER, L_SHOULDER, HEAD}) this.hold(i, this.x[i] - this.leftX * sway, this.y[i], this.z[i] - this.leftZ * sway, 0.5);
			// hands on the floor under its shoulders while its pushing up
			if (this.rise < 0.65) {
				if (!this.off[2]) this.hold(R_HAND, this.x[R_SHOULDER] - this.leftX * 0.15, this.floor, this.z[R_SHOULDER] - this.leftZ * 0.15, 0.3);
				if (!this.off[3]) this.hold(L_HAND, this.x[L_SHOULDER] + this.leftX * 0.15, this.floor, this.z[L_SHOULDER] + this.leftZ * 0.15, 0.3);
			}
		}
		if (this.homing || this.rising) {
			// its hips come back over where the mob really is
			double pull = this.rising ? 0.06 + 0.2 * this.rise : 0.18;
			double dx = (this.homeX - this.x[PELVIS]) * pull, dz = (this.homeZ - this.z[PELVIS]) * pull;
			for (int i : new int[] {PELVIS, R_HIP, L_HIP, NECK}) this.hold(i, this.x[i] + dx, this.y[i], this.z[i] + dz, 1);
		}
		for (int i : new int[] {PELVIS, R_HIP, L_HIP}) this.hold(i, this.x[i], this.floor + 0.75, this.z[i], 0.6 * legs);
		this.hold(NECK, this.x[NECK] + (this.x[PELVIS] - this.x[NECK]) * 0.25, this.floor + 1.5, this.z[NECK] + (this.z[PELVIS] - this.z[NECK]) * 0.25, 0.45 * back);
		this.hold(HEAD, this.x[NECK], this.y[NECK] + 0.5, this.z[NECK], 0.4 * back);
		// shoulders stay square to the way it was facing so it doesnt spin round like a top
		this.hold(R_SHOULDER, this.x[NECK] - this.leftX * 5 / 16, this.y[NECK] - 0.125, this.z[NECK] - this.leftZ * 5 / 16, 0.3 * back);
		this.hold(L_SHOULDER, this.x[NECK] + this.leftX * 5 / 16, this.y[NECK] - 0.125, this.z[NECK] + this.leftZ * 5 / 16, 0.3 * back);
		// arms go out and wave about for balance
		if (!this.rising) {
			for (int f = 0; f < 2; f++) {
				int hand = f == 0 ? R_HAND : L_HAND;
				if (this.off[2 + f]) continue;
				// a slow wave not a shake: each arm swings out and up and back on its own beat
				double out = (f == 0 ? -1 : 1) * 0.03 * b, wave = Math.sin(this.age * 0.5 + f * 2.2) * 0.014 * b;
				this.x[hand] += this.leftX * (out + wave);
				this.y[hand] += 0.028 * b + Math.cos(this.age * 0.4 + f * 1.3) * 0.01 * b;
				this.z[hand] += this.leftZ * (out + wave);
			}
		}
		// stepping: when its hips have gone too far from over its feet, the foot thats furthest
		// behind comes forward and lands out past the hips to catch it
		if (!this.rising && !this.homing && this.stepFoot < 0) {
			double offX = this.x[PELVIS] - (this.plantX[0] + this.plantX[1]) / 2, offZ = this.z[PELVIS] - (this.plantZ[0] + this.plantZ[1]) / 2;
			double far = Math.sqrt(offX * offX + offZ * offZ);
			if (far > 0.2) {
				if (this.steps >= this.mostSteps) {
					// out of steps: either its legs go, or it hauls itself back over its feet
					if (this.mayFall) this.balance = 0F;
					else for (int i : new int[] {PELVIS, R_HIP, L_HIP, NECK}) this.hold(i, this.x[i] - offX * 0.3, this.y[i], this.z[i] - offZ * 0.3, 1);
				} else {
					double d0 = (this.plantX[0] - this.x[PELVIS]) * offX + (this.plantZ[0] - this.z[PELVIS]) * offZ;
					double d1 = (this.plantX[1] - this.x[PELVIS]) * offX + (this.plantZ[1] - this.z[PELVIS]) * offZ;
					int f = d0 < d1 ? 0 : 1;
					this.stepX[f] = this.plantX[f];
					this.stepZ[f] = this.plantZ[f];
					double reach = 0.24 + Math.min(0.2, far * 0.4), out = (f == 0 ? -1 : 1) * 0.12;
					this.plantX[f] = this.x[PELVIS] + offX / far * reach + this.leftX * out;
					this.plantZ[f] = this.z[PELVIS] + offZ / far * reach + this.leftZ * out;
					this.stepFoot = f;
					this.stepAge = 0;
					this.steps++;
				}
			}
		}
		this.balance = Math.max(0F, this.balance - this.give);
	}

	private int root(int part) {
		return this.off[part] ? LOOSE[part] : JOINT[part];
	}

	// shove 1 bit of the body (the bit that got shot), the rest gets dragged along a little
	public void shove(int part, Vec3 push) {
		for (int i = 0; i < REST.length; i++) this.kick(i, push.scale(0.25));
		if (part >= 0 && part < OF_PART.length) {
			for (int i : OF_PART[part]) this.kick(i, push.scale(0.75));
		}
	}

	private void kick(int i, Vec3 push) {
		this.ox[i] -= push.x;
		this.oy[i] -= push.y;
		this.oz[i] -= push.z;
	}

	// a bit comes off and gets thrown. hanging = its still on a rope of guts
	public void tearOff(int part, Vec3 fling, boolean hanging) {
		if (part < 0 || part >= 6 || part == 1 || this.off[part]) return;
		int joint = JOINT[part], loose = LOOSE[part];
		this.x[loose] = this.x[joint];
		this.y[loose] = this.y[joint];
		this.z[loose] = this.z[joint];
		this.ox[loose] = this.ox[joint];
		this.oy[loose] = this.oy[joint];
		this.oz[loose] = this.oz[joint];
		this.off[part] = true;
		this.roped[part] = hanging;
		this.kick(loose, fling);
		this.kick(END[part], fling);
		for (double[] p : this.rope[part]) {
			p[0] = p[3] = this.x[joint];
			p[1] = p[4] = this.y[joint];
			p[2] = p[5] = this.z[joint];
		}
	}

	public void tick(ClientLevel level) {
		if (this.asleep) {
			// did anything shove it (that changes where a point "was")
			boolean shoved = false;
			for (int i = 0; i < POINTS && !shoved; i++) shoved = this.x[i] != this.ox[i] || this.y[i] != this.oy[i] || this.z[i] != this.oz[i];
			if (!shoved) return;
			this.asleep = false;
			this.still = 0;
		}
		this.step(level);
		if (!this.canSleep) {
			this.still = 0;
			return;
		}
		double most = 0;
		for (int i = 0; i < POINTS; i++) most = Math.max(most, Math.abs(this.x[i] - this.ox[i]) + Math.abs(this.y[i] - this.oy[i]) + Math.abs(this.z[i] - this.oz[i]));
		this.still = most < 0.006 ? this.still + 1 : 0;
		if (this.still < 12) return;
		this.asleep = true;
		for (int i = 0; i < POINTS; i++) {
			this.ox[i] = this.drawX[i] = this.x[i];
			this.oy[i] = this.drawY[i] = this.y[i];
			this.oz[i] = this.drawZ[i] = this.z[i];
		}
	}

	private void step(ClientLevel level) {
		for (int i = 0; i < POINTS; i++) {
			this.drawX[i] = this.x[i];
			this.drawY[i] = this.y[i];
			this.drawZ[i] = this.z[i];
		}
		this.age++;
		double[] sx = new double[POINTS], sy = new double[POINTS], sz = new double[POINTS];   // where they were at the start of the tick
		for (int i = 0; i < POINTS; i++) {
			if (i >= REST.length && !this.off[i == 11 ? 0 : i - 10]) continue;     // a loose end thats not loose yet
			double vx = (this.x[i] - this.ox[i]) * AIR, vy = (this.y[i] - this.oy[i]) * AIR, vz = (this.z[i] - this.oz[i]) * AIR;
			sx[i] = this.ox[i] = this.x[i];
			sy[i] = this.oy[i] = this.y[i];
			sz[i] = this.oz[i] = this.z[i];
			this.x[i] += vx;
			this.y[i] += vy - GRAVITY;
			this.z[i] += vz;
		}
		this.muscles(level.getRandom());
		// pull the sticks straight, stop at blocks, and again (the more goes the stiffer it is)
		for (int round = 0; round < 3; round++) {
			for (int go = 0; go < 3; go++) this.sticks();
			for (int i = 0; i < POINTS; i++) {
				if (i >= REST.length && !this.off[i == 11 ? 0 : i - 10]) continue;
				double[] to = stop(level, sx[i], sy[i], sz[i], this.x[i], this.y[i], this.z[i]);
				this.x[i] = to[0];
				this.y[i] = to[1];
				this.z[i] = to[2];
			}
		}
		for (int part = 0; part < 6; part++) {
			if (this.off[part] && this.roped[part]) this.ropeTick(level, part);
		}
	}

	private void sticks() {
		for (int i = 0; i < STICKS.length; i++) this.pull(STICKS[i][0], STICKS[i][1], LENGTH[i], 0);
		for (int part = 0; part < 6; part++) {
			if (part == 1) continue;
			this.pull(this.root(part), END[part], LONG[part], 0);
			// hanging by its guts: it can only get as far as the rope is long
			if (this.off[part] && this.roped[part]) this.pull(JOINT[part], LOOSE[part], (float) ROPE_LONG, 1);
		}
		for (int[] apart : APART) {
			if (!this.off[apart[3]] && !this.off[apart[4]]) this.pull(apart[0], apart[1], apart[2] / 16F, -1);
		}
	}

	// move 2 points so theyre "want" apart. how: 0 = always, -1 = only if theyre too close, 1 = only if theyre too far
	private void pull(int a, int b, float want, int how) {
		double dx = this.x[b] - this.x[a], dy = this.y[b] - this.y[a], dz = this.z[b] - this.z[a];
		double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
		if (far < 1.0E-6 || (how < 0 && far >= want) || (how > 0 && far <= want)) return;
		double fix = (far - want) / far * 0.5;
		this.x[a] += dx * fix;
		this.y[a] += dy * fix;
		this.z[a] += dz * fix;
		this.x[b] -= dx * fix;
		this.y[b] -= dy * fix;
		this.z[b] -= dz * fix;
	}

	// a point can only get as far as the blocks let it, from where it was at the start of the tick
	static double[] stop(ClientLevel level, double sx, double sy, double sz, double x, double y, double z) {
		double xa = x - sx, ya = y - sy, za = z - sz;
		if (xa == 0 && ya == 0 && za == 0) return new double[] {x, y, z};
		AABB box = new AABB(sx - THICK, sy - UNDER, sz - THICK, sx + THICK, sy - UNDER + 2 * THICK, sz + THICK);
		Vec3 can = Entity.collideBoundingBox(CollisionContext.empty(), new Vec3(xa, ya, za), box, level, List.of());
		double slide = can.y != ya && ya < 0 ? SLIDE : 1;     // its on the floor: it drags
		return new double[] {sx + can.x * slide, sy + can.y, sz + can.z * slide};
	}

	// the rope of guts: a chain from where the bit came off to the bit, it sags and lies on the floor
	private void ropeTick(ClientLevel level, int part) {
		double[][] chain = this.rope[part];
		int from = JOINT[part], to = LOOSE[part];
		for (double[] p : chain) {
			double vx = (p[0] - p[3]) * 0.9, vy = (p[1] - p[4]) * 0.9, vz = (p[2] - p[5]) * 0.9;
			p[3] = p[0];
			p[4] = p[1];
			p[5] = p[2];
			p[0] += vx;
			p[1] += vy - GRAVITY;
			p[2] += vz;
		}
		for (int go = 0; go < 4; go++) {
			for (int i = 0; i <= ROPE; i++) {
				// each piece: from the point before (or the body) to the next (or the bit). the 2 ends dont get moved by it
				double ax = i == 0 ? this.x[from] : chain[i - 1][0], ay = i == 0 ? this.y[from] : chain[i - 1][1], az = i == 0 ? this.z[from] : chain[i - 1][2];
				double bx = i == ROPE ? this.x[to] : chain[i][0], by = i == ROPE ? this.y[to] : chain[i][1], bz = i == ROPE ? this.z[to] : chain[i][2];
				double dx = bx - ax, dy = by - ay, dz = bz - az, far = Math.sqrt(dx * dx + dy * dy + dz * dz);
				if (far <= ROPE_PIECE || far < 1.0E-6) continue;
				double fix = (far - ROPE_PIECE) / far * (i == 0 || i == ROPE ? 1.0 : 0.5);
				if (i > 0) {
					chain[i - 1][0] += dx * fix;
					chain[i - 1][1] += dy * fix;
					chain[i - 1][2] += dz * fix;
				}
				if (i < ROPE) {
					chain[i][0] -= dx * fix;
					chain[i][1] -= dy * fix;
					chain[i][2] -= dz * fix;
				}
			}
		}
		for (double[] p : chain) {
			double[] stopped = stop(level, p[3], p[4], p[5], p[0], p[1], p[2]);
			p[0] = stopped[0];
			p[1] = stopped[1];
			p[2] = stopped[2];
		}
	}

	// ---- drawing: put the models parts where the points are ----
	// the frame = where minecraft is about to draw this body: its spot, which way it faces, its size
	public void apply(HumanoidModel<?> model, double fx, double fy, double fz, float bodyRot, float scale, float partial) {
		float[][] m = this.drawn;
		double turn = Math.toRadians(180 - bodyRot), cos = Math.cos(turn), sin = Math.sin(turn);
		for (int i = 0; i < POINTS; i++) {
			toModel(m[i], this.drawX[i] + (this.x[i] - this.drawX[i]) * partial, this.drawY[i] + (this.y[i] - this.drawY[i]) * partial,
					this.drawZ[i] + (this.z[i] - this.drawZ[i]) * partial, fx, fy, fz, scale, cos, sin);
		}
		for (int part = 0; part < 6; part++) {
			if (!this.off[part] || !this.roped[part]) continue;
			float[][] line = this.drawnRope[part];
			line[0] = m[JOINT[part]];
			line[ROPE + 1] = m[LOOSE[part]];
			for (int i = 0; i < ROPE; i++) {
				double[] p = this.rope[part][i];
				toModel(line[i + 1], p[3] + (p[0] - p[3]) * partial, p[4] + (p[1] - p[4]) * partial, p[5] + (p[2] - p[5]) * partial, fx, fy, fz, scale, cos, sin);
			}
		}
		float[] across = sub(m[L_SHOULDER], m[R_SHOULDER]);
		float[] side = this.place(model.body, m[NECK], sub(m[PELVIS], m[NECK]), across);
		this.place(model.head, m[this.root(0)], sub(m[this.root(0)], m[HEAD]), side);
		// an arm lying straight out sideways points the same way as "side", which is no good for working
		// out how its twisted (it flipped round and round on tiny movements): those use the bodys front instead
		float[] spine = sub(m[PELVIS], m[NECK]);
		float[] front = {side[1] * spine[2] - side[2] * spine[1], side[2] * spine[0] - side[0] * spine[2], side[0] * spine[1] - side[1] * spine[0]};
		for (int arm = 2; arm <= 3; arm++) {
			float[] down = sub(m[arm == 2 ? R_HAND : L_HAND], m[this.root(arm)]);
			float length = (float) Math.sqrt(down[0] * down[0] + down[1] * down[1] + down[2] * down[2]);
			float along = length < 1.0E-4F ? 0 : Math.abs(down[0] * side[0] + down[1] * side[1] + down[2] * side[2]) / length;
			this.place(arm == 2 ? model.rightArm : model.leftArm, m[this.root(arm)], down, along > 0.75F ? front : side);
		}
		this.place(model.rightLeg, m[this.root(4)], sub(m[R_FOOT], m[this.root(4)]), side);
		this.place(model.leftLeg, m[this.root(5)], sub(m[L_FOOT], m[this.root(5)]), side);
	}

	// world -> the models pixels, the Ragdoll() maths backwards
	private static void toModel(float[] out, double wx, double wy, double wz, double fx, double fy, double fz, float scale, double cos, double sin) {
		wx = (wx - fx) / scale;
		wy = (wy - UNDER - fy) / scale;
		wz = (wz - fz) / scale;
		double lx = wx * cos - wz * sin, lz = wx * sin + wz * cos;
		out[0] = (float) (-lx * 16);
		out[1] = (float) ((1.501 - wy) * 16);
		out[2] = (float) (lz * 16);
	}

	private static float[] sub(float[] a, float[] b) {
		return new float[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
	}

	// put a part at "pivot" with its long way (its down) pointing along "down". "hint" is roughly
	// which way its left side should face so it isnt twisted. gives back the side it ended up with
	private float[] place(ModelPart part, float[] pivot, float[] down, float[] hint) {
		float dl = (float) Math.sqrt(down[0] * down[0] + down[1] * down[1] + down[2] * down[2]);
		if (dl < 1.0E-4F) return hint;
		float yx = down[0] / dl, yy = down[1] / dl, yz = down[2] / dl;
		// the side, squared up against the long way
		float dot = hint[0] * yx + hint[1] * yy + hint[2] * yz;
		float xx = hint[0] - yx * dot, xy = hint[1] - yy * dot, xz = hint[2] - yz * dot;
		float xl = (float) Math.sqrt(xx * xx + xy * xy + xz * xz);
		if (xl < 1.0E-4F) {
			xx = 1 - yx * yx;
			xy = -yx * yy;
			xz = -yx * yz;
			xl = (float) Math.sqrt(xx * xx + xy * xy + xz * xz);
			if (xl < 1.0E-4F) return hint;
		}
		xx /= xl;
		xy /= xl;
		xz /= xl;
		// the front = side x long
		float zz = xx * yy - xy * yx;
		// a model part is turned by z then y then x, work those 3 angles back out of the 3 directions
		float turnY = (float) Math.asin(Math.max(-1F, Math.min(1F, -xz)));
		float turnX = (float) Math.atan2(yz, zz);
		float turnZ = (float) Math.atan2(xy, xx);
		float f = this.fade;
		part.x += (pivot[0] - part.x) * f;
		part.y += (pivot[1] - part.y) * f;
		part.z += (pivot[2] - part.z) * f;
		part.xRot = turn(part.xRot, turnX, f);
		part.yRot = turn(part.yRot, turnY, f);
		part.zRot = turn(part.zRot, turnZ, f);
		return new float[] {xx, xy, xz};
	}

	// from 1 angle toward another the short way round
	private static float turn(float from, float to, float by) {
		float gap = (float) Math.IEEEremainder(to - from, Math.PI * 2);
		return from + gap * by;
	}

	// ------------------------------------------------------------------------------------------
	// the ragdoll for everything thats NOT shaped like a person (pigs, cows, creepers, spiders...).
	// i dont know where their legs and heads are, every mob is built different, so the whole mob is
	// 1 stiff box the size of its hit box: 8 corners joined by sticks. it gets knocked over, tumbles,
	// slides and lies however it lands. the mob gets drawn turned the way the box ended up.
	// its legs (and arms, wings, tail) arent stiff tho: they flop about off the box (Gore.flop)
	// ------------------------------------------------------------------------------------------
	public static final class Tumble {
		private final double[] x = new double[8], y = new double[8], z = new double[8], ox = new double[8], oy = new double[8], oz = new double[8];
		// same as the ragdoll: where it was at the start of the tick (for drawing), and going to sleep when its stopped
		private final double[] drawX = new double[8], drawY = new double[8], drawZ = new double[8];
		public boolean canSleep;
		private boolean asleep;
		private int still;
		private final float[][] length = new float[8][8];
		private final double wide, tall;
		public float fade = 1F;

		public Tumble(LivingEntity body) {
			Vec3 at = body.position(), moving = body.getDeltaMovement();
			this.wide = Math.max(0.15, body.getBbWidth() * 0.4);
			this.tall = Math.max(0.3, body.getBbHeight() * 0.9);
			for (int i = 0; i < 8; i++) {
				// corner i: the 1s 2s and 4s place of i say which side its on (x, y, z)
				this.x[i] = at.x + ((i & 1) == 0 ? -this.wide : this.wide);
				this.y[i] = at.y + ((i & 2) == 0 ? 0 : this.tall) + UNDER;
				this.z[i] = at.z + ((i & 4) == 0 ? -this.wide : this.wide);
				this.ox[i] = this.x[i] - moving.x;
				this.oy[i] = this.y[i] - Math.max(-0.3, Math.min(0.3, moving.y));
				this.oz[i] = this.z[i] - moving.z;
				this.drawX[i] = this.x[i];
				this.drawY[i] = this.y[i];
				this.drawZ[i] = this.z[i];
			}
			for (int a = 0; a < 8; a++) {
				for (int b = 0; b < 8; b++) {
					this.length[a][b] = (float) Math.sqrt((this.x[a] - this.x[b]) * (this.x[a] - this.x[b]) + (this.y[a] - this.y[b]) * (this.y[a] - this.y[b])
							+ (this.z[a] - this.z[b]) * (this.z[a] - this.z[b]));
				}
			}
		}

		// it gets pushed, hops off the floor a bit and gets SPUN the way the push goes (top goes with
		// the push, bottom goes the other way) so it goes over and lands on its side or its back.
		// without the spin a box just slides and the dead mob would stand there looking fine
		public void shove(Vec3 push) {
			double flat = Math.sqrt(push.x * push.x + push.z * push.z);
			double dx = flat < 1.0E-5 ? 1 : push.x / flat, dz = flat < 1.0E-5 ? 0 : push.z / flat;
			double spin = Math.min(0.34, 0.16 + flat * 0.5);
			double cx = 0, cy = 0, cz = 0;
			for (int i = 0; i < 8; i++) {
				cx += this.x[i] / 8;
				cy += this.y[i] / 8;
				cz += this.z[i] / 8;
			}
			for (int i = 0; i < 8; i++) {
				double rx = this.x[i] - cx, ry = this.y[i] - cy, rz = this.z[i] - cz;
				// spinning round the line that lies flat and square to the push
				double along = rx * dx + rz * dz;
				this.ox[i] -= push.x * 0.5 + spin * dx * ry;
				this.oy[i] -= push.y * 0.5 + 0.2 - spin * along;
				this.oz[i] -= push.z * 0.5 + spin * dz * ry;
			}
		}

		// the mob itself moved: the box goes with it
		public void carry(double dx, double dy, double dz) {
			for (int i = 0; i < 8; i++) {
				this.x[i] += dx;
				this.y[i] += dy;
				this.z[i] += dz;
				this.ox[i] += dx;
				this.oy[i] += dy;
				this.oz[i] += dz;
				this.drawX[i] += dx;
				this.drawY[i] += dy;
				this.drawZ[i] += dz;
			}
		}

		// still alive: it cant get further than "most" from where the mob really is
		public void leash(double x, double z, double most) {
			Vec3 at = this.spot();
			double dx = at.x - x, dz = at.z - z, far = Math.sqrt(dx * dx + dz * dz);
			if (far <= most) return;
			double back = (far - most) * 0.35 / far;
			this.carry(-dx * back, 0, -dz * back);
		}

		// where the body is: the middle of the box, down on its lowest corner
		public Vec3 spot() {
			double cx = 0, cz = 0, low = Double.MAX_VALUE;
			for (int i = 0; i < 8; i++) {
				cx += this.x[i] / 8;
				cz += this.z[i] / 8;
				low = Math.min(low, this.y[i]);
			}
			return new Vec3(cx, low - UNDER, cz);
		}

		// a player is walking thru it: the corners inside the players box get shoved out and take some of the players speed
		public void pushedBy(AABB box, double cx, double cz, double vx, double vz) {
			for (int i = 0; i < 8; i++) {
				if (!box.contains(this.x[i], this.y[i], this.z[i])) continue;
				double dx = this.x[i] - cx, dz = this.z[i] - cz, far = Math.sqrt(dx * dx + dz * dz);
				if (far < 1.0E-3) {
					dx = 1;
					dz = 0;
					far = 1;
				}
				this.x[i] += dx / far * 0.05;
				this.z[i] += dz / far * 0.05;
				this.ox[i] -= vx * 0.45;
				this.oy[i] -= 0.02;
				this.oz[i] -= vz * 0.45;
			}
		}

		// a bullet from "from" going "way" for "reach" blocks: how far along it hits this (-1 = misses).
		// the whole mob counts as 1 ball
		public double shotBy(Vec3 from, Vec3 way, double reach) {
			double cx = 0, cy = 0, cz = 0;
			for (int i = 0; i < 8; i++) {
				cx += this.x[i] / 8;
				cy += this.y[i] / 8;
				cz += this.z[i] / 8;
			}
			double along = (cx - from.x) * way.x + (cy - from.y) * way.y + (cz - from.z) * way.z;
			if (along < 0 || along > reach) return -1;
			double dx = from.x + way.x * along - cx, dy = from.y + way.y * along - cy, dz = from.z + way.z * along - cz;
			double fat = Math.max(this.wide * 1.3, this.tall * 0.55);
			return dx * dx + dy * dy + dz * dz > fat * fat ? -1 : along;
		}

		// a little knock that rocks it but doesnt put it over (its been shot and its still alive)
		public void jolt(Vec3 push) {
			for (int i = 0; i < 8; i++) {
				double much = (i & 2) == 0 ? 0.1 : 0.9;
				this.ox[i] -= push.x * much;
				this.oy[i] -= 0.03;
				this.oz[i] -= push.z * much;
			}
		}

		public void tick(ClientLevel level) {
			if (this.asleep) {
				// did anything shove it (that changes where a point "was")
				boolean shoved = false;
				for (int i = 0; i < 8 && !shoved; i++) shoved = this.x[i] != this.ox[i] || this.y[i] != this.oy[i] || this.z[i] != this.oz[i];
				if (!shoved) return;
				this.asleep = false;
				this.still = 0;
			}
			this.step(level);
			if (!this.canSleep) {
				this.still = 0;
				return;
			}
			double most = 0;
			for (int i = 0; i < 8; i++) most = Math.max(most, Math.abs(this.x[i] - this.ox[i]) + Math.abs(this.y[i] - this.oy[i]) + Math.abs(this.z[i] - this.oz[i]));
			this.still = most < 0.006 ? this.still + 1 : 0;
			if (this.still < 12) return;
			this.asleep = true;
			for (int i = 0; i < 8; i++) {
				this.ox[i] = this.drawX[i] = this.x[i];
				this.oy[i] = this.drawY[i] = this.y[i];
				this.oz[i] = this.drawZ[i] = this.z[i];
			}
		}

		private void step(ClientLevel level) {
			for (int i = 0; i < 8; i++) {
				this.drawX[i] = this.x[i];
				this.drawY[i] = this.y[i];
				this.drawZ[i] = this.z[i];
			}
			double[] sx = new double[8], sy = new double[8], sz = new double[8];
			for (int i = 0; i < 8; i++) {
				double vx = (this.x[i] - this.ox[i]) * AIR, vy = (this.y[i] - this.oy[i]) * AIR, vz = (this.z[i] - this.oz[i]) * AIR;
				sx[i] = this.ox[i] = this.x[i];
				sy[i] = this.oy[i] = this.y[i];
				sz[i] = this.oz[i] = this.z[i];
				this.x[i] += vx;
				this.y[i] += vy - GRAVITY;
				this.z[i] += vz;
			}
			for (int round = 0; round < 3; round++) {
				for (int go = 0; go < 3; go++) {
					for (int a = 0; a < 8; a++) {
						for (int b = a + 1; b < 8; b++) {
							double dx = this.x[b] - this.x[a], dy = this.y[b] - this.y[a], dz = this.z[b] - this.z[a];
							double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
							if (far < 1.0E-6) continue;
							double fix = (far - this.length[a][b]) / far * 0.5;
							this.x[a] += dx * fix;
							this.y[a] += dy * fix;
							this.z[a] += dz * fix;
							this.x[b] -= dx * fix;
							this.y[b] -= dy * fix;
							this.z[b] -= dz * fix;
						}
					}
				}
				for (int i = 0; i < 8; i++) {
					double[] to = stop(level, sx[i], sy[i], sz[i], this.x[i], this.y[i], this.z[i]);
					this.x[i] = to[0];
					this.y[i] = to[1];
					this.z[i] = to[2];
				}
			}
		}

		// how the box lies rn: out[0..2] = where the middle of its bottom is, out[3..11] = the 3 ways
		// its side, its up and its front point now (they started as x, y and z), out[12] = the floor under it
		public void lie(double[] out, float partial) {
			double[] px = new double[8], py = new double[8], pz = new double[8];
			double mx = 0, my = 0, mz = 0;
			for (int i = 0; i < 8; i++) {
				px[i] = this.drawX[i] + (this.x[i] - this.drawX[i]) * partial;
				py[i] = this.drawY[i] + (this.y[i] - this.drawY[i]) * partial;
				pz[i] = this.drawZ[i] + (this.z[i] - this.drawZ[i]) * partial;
				mx += px[i] / 8;
				my += py[i] / 8;
				mz += pz[i] / 8;
			}
			double[] side = new double[3], up = new double[3];
			for (int i = 0; i < 8; i++) {
				double s = (i & 1) == 0 ? -1 : 1, u = (i & 2) == 0 ? -1 : 1;
				side[0] += px[i] * s;
				side[1] += py[i] * s;
				side[2] += pz[i] * s;
				up[0] += px[i] * u;
				up[1] += py[i] * u;
				up[2] += pz[i] * u;
			}
			double ul = Math.sqrt(up[0] * up[0] + up[1] * up[1] + up[2] * up[2]);
			if (ul < 1.0E-6) { up[0] = 0; up[1] = 1; up[2] = 0; ul = 1; }
			for (int k = 0; k < 3; k++) up[k] /= ul;
			double dot = side[0] * up[0] + side[1] * up[1] + side[2] * up[2];
			for (int k = 0; k < 3; k++) side[k] -= up[k] * dot;
			double sl = Math.sqrt(side[0] * side[0] + side[1] * side[1] + side[2] * side[2]);
			if (sl < 1.0E-6) { side[0] = 1; side[1] = 0; side[2] = 0; sl = 1; }
			for (int k = 0; k < 3; k++) side[k] /= sl;
			out[0] = mx - up[0] * this.tall / 2;
			out[1] = my - up[1] * this.tall / 2 - UNDER;
			out[2] = mz - up[2] * this.tall / 2;
			System.arraycopy(side, 0, out, 3, 3);
			System.arraycopy(up, 0, out, 6, 3);
			double low = Double.MAX_VALUE;
			for (int i = 0; i < 8; i++) low = Math.min(low, py[i]);
			out[12] = low - UNDER;
			out[9] = side[1] * up[2] - side[2] * up[1];
			out[10] = side[2] * up[0] - side[0] * up[2];
			out[11] = side[0] * up[1] - side[1] * up[0];
		}
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
