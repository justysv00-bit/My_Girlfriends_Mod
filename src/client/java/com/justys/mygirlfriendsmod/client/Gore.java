package com.justys.mygirlfriendsmod.client;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.gun.GoreHitPayload;
import com.justys.mygirlfriendsmod.gun.GoreRayPayload;
import com.justys.mygirlfriendsmod.gun.GunParticles;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;

// the gore: what a body looks like after it got shot or blown up
//   wounds   a hole where the bullet went in, and a bigger one where it came out with whats inside
//            showing (brain out the back of a head, ribs and an organ out the back of the body, bone
//            in an arm or leg). theyre REAL holes: the mobs skin gets cut open where the wound is
//            (compile, at the bottom) and the wound is built down inside the body under it, every
//            pixel its own little block: the dark middle is the deepest, the torn meat round it
//            comes up toward the skin, bone and guts come up the most. lined up with the mobs pixels
//   chunks   a killing shot to the head takes the top of it off and u see the brain. enough shot
//            or a blast tears arms, legs and heads right off: the bit flies away and lies there,
//            both cut ends are raw with the bone sticking out, and sometimes its still hanging on
//            by a rope of guts. bits fly off too (BloodParticle.Gib)
//   ragdoll  bodies move for real, shoved by what hit them, and they fight it:
//              shot and still alive = it stumbles back, steps to catch itself, gets its feet back
//              shot in the leg      = the leg goes, its on the floor a couple of seconds, then it
//                                     pushes itself back up
//              shot dead            = it staggers a few steps while its legs give out, then drops
//                                     (head shots and explosions just drop it / throw it)
//            person shaped mobs get all that (Ragdoll), every other mob rocks or tumbles over as 1
//            piece (Ragdoll.Tumble) with its legs flopping about loose (flop).
//            u can shoot a body on the floor (ray) and kick it along by walking into it
// the server only says where a body got hit (gun/GoreHitPayload), everything here is just looks.
//   faces    a killing shot to the head wrecks the face: skull, teeth, an eye hanging out, brain
//   bellies  a killing shot to the body opens it up: ribs, organs, and the intestines hang out
// wounds, faces and bellies work on EVERY mob (villagers, pigs, cows...). arms legs and heads coming
// off is only for mobs shaped like a person (zombies, players, piglins, skeletons...)
public final class Gore {
	private Gore() {}

	public static final int HEAD = 0, BODY = 1, R_ARM = 2, L_ARM = 3, R_LEG = 4, L_LEG = 5, PARTS = 6;
	// every parts box round its own middle point, in the models pixels: {x from, y from, z from, x to, y to, z to}
	private static final float[][] BOX = {{-4, -8, -4, 4, 0, 4}, {-4, 0, -2, 4, 12, 2}, {-3, -2, -2, 1, 10, 2}, {-1, -2, -2, 3, 10, 2},
			{-2, 0, -2, 2, 12, 2}, {-2, 0, -2, 2, 12, 2}};
	// and where that middle point is on a body standing normal
	private static final float[][] PIVOT = {{0, 0, 0}, {0, 0, 0}, {-5, 2, 0}, {5, 2, 0}, {-1.9F, 12, 0}, {1.9F, 12, 0}};

	private static final float HEAD_LEFT = 0.45F;   // how much of a head is left when the top got taken off
	private static final int MOST_WOUNDS = 24;
	// a leg shot: it stumbles about on the leg for STUMBLE ticks while the leg gives out, falls, and is down
	// till DOWN_TICKS are up. then RISE_TICKS to get back on its feet (the server keeps it still for 90, gun/GunShooting)
	private static final int STUMBLE_TICKS = 26, DOWN_TICKS = 50, RISE_TICKS = 34, GET_UP_TICKS = 10;

	private static final Identifier ENTRY = picture("entry"), EXIT_FLESH = picture("exit_flesh"), EXIT_RIBS = picture("exit_ribs"),
			EXIT_BRAIN = picture("exit_brain"), STUMP = picture("stump"), BRAIN_TOP = picture("brain_top"), BONE = picture("bone"), GUT = picture("gut"),
			FACE = picture("face_gone"), SKULL = picture("skull_gone"), BELLY = picture("belly");

	private static Identifier picture(String name) {
		return MyGirlfriendsMod.id("textures/entity/gore/" + name + ".png");
	}

	// how far every pixel of every wound picture sticks out (tools/vfx/make_blood.py writes the file):
	// size = pixels across, out = 1 number per pixel, -1 for a see thru pixel
	private record Shape(int size, float[] out) {}

	private static final float STEP = 0.15F;       // 1 step of sticking out, in mob pixels
	private static final Map<String, Shape> SHAPES = new HashMap<>();

	static {
		try (InputStream file = Gore.class.getResourceAsStream("/assets/my_girlfriends_mod/gore_heights.txt")) {
			if (file != null) {
				for (String line : new String(file.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
					String[] bits = line.trim().split(" ");
					if (bits.length != 3) continue;
					int size = Integer.parseInt(bits[1]);
					if (bits[2].length() != size * size) continue;
					float[] out = new float[size * size];
					for (int i = 0; i < out.length; i++) {
						char c = bits[2].charAt(i);
						out[i] = c == '.' ? -1F : (c - '0') * STEP;
					}
					SHAPES.put("textures/entity/gore/" + bits[0] + ".png", new Shape(size, out));
				}
			}
		} catch (Exception e) {
			MyGirlfriendsMod.LOGGER.warn("couldnt read gore_heights.txt, wounds will be flat", e);
		}
	}

	// 1 wound picture on a body. every model is a bunch of boxes: this says which box (the path of
	// its part + which box of that part), which face of it (axis 0 1 2 = x y z, side = which end),
	// where the middle of the picture is on that face and half how big it is, in the boxes own pixels.
	// guts = a rope of intestines hangs out of it
	// box = that boxes real size. over = the overlay boxes sitting right on top of it (hat, jacket,
	// sleeves...) which have to get the same hole cut in them or ud just see the skin under the hat
	private record Mark(ModelPart.Cube cube, float[] box, List<Box> over, int axis, int side, float x, float y, float z, float hu, float hv,
			Identifier texture, boolean guts) {}

	// a hit thats waiting for the body to get drawn: the bullets line in the models own space
	// {start x y z, way x y z}, the flags the server sent, and where it was in the world
	// world = the line is in the worlds space not the models (a body on the floor got shot, Gore.ray)
	private record Shot(float[] ray, int flags, Vec3 at, Vec3 way, boolean world) {}

	// 1 box of a model while a hit gets worked out: toLocal turns model space into the boxes own space
	private record Box(String path, ModelPart.Cube cube, Matrix4f toLocal, float[] box) {}

	// 1 face of 1 box with holes in it, chopped into a grid of little squares (half a mob pixel each).
	// for every square: which wound owns it (-1 = skin, not cut), how deep the wound is there
	// (top, 0 = level with the skin, minus = down inside) and which pixel of the wound picture it shows.
	// cavity = the wound gets drawn inside this 1 (false for the overlay boxes, they only get cut)
	private static final class Face {
		float[] box;
		int axis, side, nu, nv;
		int[] owner;
		float[] top, u, v;
		boolean cavity;
	}

	private static final float CELL = 0.5F;        // how big a square of the grid is, in mob pixels
	private static final float DEPTH = 1.6F;       // how far under the skin the deepest bit of a wound is

	private static final class Body {
		final List<Mark> marks = new ArrayList<>();
		final List<Shot> shots = new ArrayList<>();
		final Map<ModelPart.Cube, Face[]> carves = new IdentityHashMap<>();   // every box thats got holes in it
		boolean dirty;             // the wounds changed, the holes need working out again
		boolean face, belly;       // the face is already wrecked / the belly is already open (1 of each is plenty)
		final boolean[] gone = new boolean[PARTS];
		// the boxes that are its nose or snout, once its face is gone they dont get drawn anymore (it fell off)
		final java.util.Set<ModelPart.Cube> noses = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
		final Vec3[] tear = new Vec3[PARTS];   // bits that are about to come off, and which way they get thrown
		boolean person, baby, drawn;
		Ragdoll ragdoll;
		Ragdoll.Tumble tumble;         // the 1 piece ragdoll for mobs that arent person shaped
		int down;              // ticks left lying there after a leg shot (0 = not floored)
		int stagger;           // ticks left stumbling about on its feet after a shot that didnt put it down
		float rise = -1F;      // getting back up off the floor: 0 to 1, -1 = its not
		boolean dry;           // theres no blood in it
		// for the floppy legs of mobs that arent person shaped (flop): how the tumbling box is turned
		// and lifted this frame, the floor under it, and for every leg {which way it points, how fast
		// thats changing, which way it pointed last tick} in the worlds directions
		Quaternionf turn;
		float liftY, floor;
		final Map<String, float[]> limbs = new HashMap<>();
		int limbAge, limbSeen;     // ticks this body has had, and how many of them the legs have swung for
		float rot = Float.NaN, headRot, yRot;   // which way the mob faced when it died, it stays facing that way
		Vec3 spot;             // where the dead body was put last tick (follow)
		Vec3 last;             // where the mob was last tick, so a ragdoll thats still alive can ride along with it
		boolean limp, wasDead; // limp = the hit that killed it switched it off (head, explosion), no staggering
		Vec3 push;             // the last thing that hit it, for when the ragdoll starts
		int pushPart = -1;
		// where minecraft drew it last
		double x, y, z;
		float bodyRot, scale = 1F, partial;
	}

	private static final Map<Integer, Body> BODIES = new HashMap<>();
	// minecraft makes a fresh "render state" for every body every frame and draws from that later,
	// this is how the drawing code finds its way back to the body
	private static final Map<Object, Body> FRAMES = new WeakHashMap<>();
	// true while a model is being posed as a ragdoll (mixin/AnimationUtilsMixin: stops zombie arms going back up)
	public static boolean posing;

	public static void clear() {
		BODIES.clear();
		FRAMES.clear();
	}

	// ---- every tick ----
	public static void tick(Minecraft client) {
		ClientLevel level = client.level;
		if (level == null) {
			clear();
			return;
		}
		Iterator<Map.Entry<Integer, Body>> all = BODIES.entrySet().iterator();
		while (all.hasNext()) {
			Map.Entry<Integer, Body> entry = all.next();
			Body body = entry.getValue();
			if (!(level.getEntity(entry.getKey()) instanceof LivingEntity entity) || entity.isRemoved()) {
				all.remove();
				continue;
			}
			boolean dead = entity.isDeadOrDying();
			RandomSource random = level.getRandom();
			if (body.ragdoll == null && body.tumble == null && body.drawn && !body.baby && (dead || body.down > 0 || body.stagger > 0)) {
				// nothing shot it (fell, burned, got hit with a sword...): it just goes over, off to 1 side
				Vec3 push = body.push != null ? body.push : new Vec3((random.nextDouble() - 0.5) * 0.12, 0, (random.nextDouble() - 0.5) * 0.12);
				if (body.person) {
					Ragdoll doll = body.ragdoll = new Ragdoll(entity);
					doll.shove(body.pushPart, push);
					// it starts on its feet. what happens next depends: just stumbling it gets its feet back,
					// a leg shot out and it goes down in a few steps, dead gets sorted out just below
					doll.balance = 1F;
					// stumbling eases in from how it was standing, it doesnt jump into the ragdoll
					if (!dead && body.down <= 0) doll.fade = 0.2F;
					if (body.down > 0) {
						// leg shot: it hops and stumbles about on it for a second or so, then it goes
						doll.give = 1F / STUMBLE_TICKS;
						doll.mayFall = true;
						doll.mostSteps = 4;
					}
				} else {
					body.tumble = new Ragdoll.Tumble(entity);
					if (dead || body.down > 0) body.tumble.shove(push.scale(0.8));
					else body.tumble.jolt(push);
				}
				body.push = null;
			}
			if (dead && !body.wasDead) {
				// it just died: its legs give out over the next second or so and it drops. or right now, if what killed it switched it off
				body.wasDead = true;
				body.rise = -1F;
				if (body.ragdoll != null) {
					body.ragdoll.rising = false;
					body.ragdoll.mayFall = true;
					body.ragdoll.mostSteps = 2 + random.nextInt(4);
					if (body.limp) body.ragdoll.balance = 0F;
					else body.ragdoll.give = 1F / (8 + random.nextInt(18));
				}
			}
			if (dead && (body.ragdoll != null || body.tumble != null)) {
				// players walking into a body shove it along
				for (net.minecraft.world.entity.player.Player player : level.players()) {
					if (player.isSpectator() || player.distanceToSqr(entity) > 400) continue;
					net.minecraft.world.phys.AABB box = player.getBoundingBox().inflate(0.12, 0, 0.12).move(0, Ragdoll.UNDER, 0);
					double vx = player.getX() - player.xo, vz = player.getZ() - player.zo;
					if (body.ragdoll != null) body.ragdoll.pushedBy(box, player.getX(), player.getZ(), vx, vz);
					else body.tumble.pushedBy(box.inflate(0.1, 0, 0.1), player.getX(), player.getZ(), vx, vz);
				}
			}
			if (body.tumble != null) {
				if (!dead) {
					// still alive: the box rides along with the mob and stays close to where it really is,
					// so the mob (its shadow, the box bullets hit) and the body u see are in the same place
					Vec3 now = entity.position();
					if (body.last != null && now.distanceToSqr(body.last) < 4) body.tumble.carry(now.x - body.last.x, Math.max(0, now.y - body.last.y), now.z - body.last.z);   // never carried DOWN: that shoved it into the floor and it fell thru the world. it falls by itself
					body.last = now;
					body.tumble.leash(now.x, now.z, 0.35);
				}
				body.tumble.canSleep = dead;
				body.limbAge++;
				body.tumble.tick(level);
				if (dead) follow(entity, body, body.tumble.spot());
				if (dead) body.tumble.fade = 1F;
				else if (body.down > 0) body.down--;
				else if (body.stagger > 0) body.stagger--;
				else if ((body.tumble.fade -= 1F / GET_UP_TICKS) <= 0F) body.tumble = null;
			}
			if (body.ragdoll == null) continue;
			// bits that got torn off come off now. about half of them are still hanging on by their guts
			for (int part = 0; part < PARTS; part++) {
				if (body.tear[part] == null || !dead) continue;
				body.ragdoll.tearOff(part, body.tear[part], random.nextInt(5) < 3);
				body.tear[part] = null;
			}
			if (!dead) {
				// the mob got knocked back or walked: the ragdoll rides along so it never ends up somewhere else
				Vec3 now = entity.position();
				if (body.last != null && now.distanceToSqr(body.last) < 4) body.ragdoll.carry(now.x - body.last.x, Math.max(0, now.y - body.last.y), now.z - body.last.z);
				body.last = now;
				// on the floor: the body stays close to where the mob really is (the server decides that),
				// so its shadow and the box bullets hit are under the body u see
				if (body.down > 0 || body.rise >= 0F) body.ragdoll.leash(now.x, now.z, 0.45);
			}
			if (dead) {
				body.ragdoll.fade = 1F;
				body.ragdoll.homing = false;
			} else if (body.down > 0) {
				// on the floor
				body.ragdoll.fade = Math.min(1F, body.ragdoll.fade + 0.25F);
				if (--body.down == 0) body.rise = 0F;
			} else if (body.rise >= 0F) {
				// getting back up: it wiggles up (Ragdoll.muscles does the moves)
				body.rise += 1F / RISE_TICKS;
				body.ragdoll.rising = true;
				body.ragdoll.rise = Math.min(1F, body.rise);
				body.ragdoll.give = 0F;
				body.ragdoll.balance = 1F;
				body.ragdoll.anchor(entity);
				if (body.rise >= 1F) {
					// stood up. a moment to settle over its feet, then back to normal
					body.rise = -1F;
					body.ragdoll.rising = false;
					body.stagger = 6;
				}
			} else if (body.stagger > 0) {
				body.stagger--;
				body.ragdoll.fade = Math.min(1F, body.ragdoll.fade + 0.2F);
				// the last bit of a stumble its got its balance back and walks its feet back under itself
				body.ragdoll.homing = body.stagger <= 9;
				if (body.ragdoll.homing) body.ragdoll.anchor(entity);
			} else {
				// its ok again: ease from the ragdoll back to its normal walking about
				body.ragdoll.fade -= 1F / GET_UP_TICKS;
				if (body.ragdoll.fade <= 0F) {
					body.ragdoll = null;
					continue;
				}
			}
			body.ragdoll.canSleep = dead;
			body.ragdoll.tick(level);
			if (dead) follow(entity, body, body.ragdoll.spot());
		}
	}

	// a dead body gets thrown, slides, gets kicked along... and the mob itself used to stay stood
	// where it died: its shadow was back there, and when that spot went off ur screen the body
	// vanished even tho u were looking right at it. so every tick the mob gets put where its body
	// is (just in this game, the mob is dead, the server is done with it). where it was last tick
	// gets set too so its smooth in between
	private static void follow(LivingEntity entity, Body body, Vec3 spot) {
		Vec3 from = body.spot != null ? body.spot : entity.position();
		// the server still thinks the dead mob is where it died and keeps saying so, and minecraft
		// kept turning the mob to face the way it was getting dragged: the body span round and
		// snapped back. so nothing moves or turns it but this, and it keeps facing the way it died
		entity.getInterpolation().cancel();
		if (Float.isNaN(body.rot)) {
			body.rot = entity.yBodyRotO;
			body.headRot = entity.yHeadRotO;
			body.yRot = entity.yRotO;
		}
		entity.yBodyRot = entity.yBodyRotO = body.rot;
		entity.yHeadRot = entity.yHeadRotO = body.headRot;
		entity.setYRot(body.yRot);
		entity.yRotO = body.yRot;
		entity.setDeltaMovement(Vec3.ZERO);
		entity.setPos(spot.x, spot.y, spot.z);
		entity.xo = entity.xOld = from.x;
		entity.yo = entity.yOld = from.y;
		entity.zo = entity.zOld = from.z;
		body.spot = spot;
	}

	// ---- the server said a body got hit ----
	public static void hit(GoreHitPayload hit) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null || !(level.getEntity(hit.entity()) instanceof LivingEntity entity)) return;
		Body body = BODIES.computeIfAbsent(hit.entity(), id -> new Body());
		RandomSource random = level.getRandom();
		int flags = hit.flags();
		boolean dead = (flags & GoreHitPayload.DEAD) != 0, blast = (flags & GoreHitPayload.BLAST) != 0, heavy = (flags & GoreHitPayload.HEAVY) != 0,
				ball = (flags & GoreHitPayload.BALL) != 0, dry = (flags & GoreHitPayload.DRY) != 0;
		Vec3 at = new Vec3(hit.x(), hit.y(), hit.z()), way = new Vec3(hit.dx(), hit.dy(), hit.dz());
		way = way.lengthSqr() < 1.0E-6 ? new Vec3(0, 1, 0) : way.normalize();

		// the hit, in the bodys own model pixels (x toward its left arm, y down from the neck, z out its back)
		double turn = Math.toRadians(180 - entity.yBodyRot), cos = Math.cos(turn), sin = Math.sin(turn);
		Vec3 off = at.subtract(entity.position());
		float[] m = {(float) (-(off.x * cos - off.z * sin) * 16), (float) ((1.501 - off.y) * 16), (float) ((off.x * sin + off.z * cos) * 16)};
		float[] d = {(float) -(way.x * cos - way.z * sin), (float) -way.y, (float) (way.x * sin + way.z * cos)};
		int part = m[1] < 0 ? HEAD : m[1] > 12 ? (m[0] < 0 ? R_LEG : L_LEG) : Math.abs(m[0]) > 3.4F ? (m[0] < 0 ? R_ARM : L_ARM) : BODY;

		// already a ragdoll (stumbling, falling, on the floor): which bit of it did the bullet really go thru
		boolean lying = body.ragdoll != null || body.tumble != null;
		if (body.ragdoll != null && !blast) {
			int[] which = new int[1];
			if (body.ragdoll.shotBy(at.subtract(way.scale(1.5)), way, 3.0, which) >= 0) part = which[0];
		}
		// what it does to the ragdoll (or will, when 1 starts)
		Vec3 push = way.scale(blast ? 0.32 : heavy ? 0.34 : ball ? 0.26 : 0.14).add(0, blast ? 0.2 : 0.04, 0);
		if (body.ragdoll != null) body.ragdoll.shove(blast ? BODY : part, push);
		else if (body.tumble != null) {
			if (dead || (flags & GoreHitPayload.KNOCKDOWN) != 0) body.tumble.shove(push.scale(0.8));
			else body.tumble.jolt(push);
		} else {
			body.push = push;
			body.pushPart = blast ? BODY : part;
		}
		if ((flags & GoreHitPayload.KNOCKDOWN) != 0) {
			body.down = DOWN_TICKS;
			body.rise = -1F;
			if (body.ragdoll != null) {
				// already stumbling about and now a leg got shot out
				body.ragdoll.rising = false;
				body.ragdoll.balance = Math.min(body.ragdoll.balance, 1F);
				body.ragdoll.homing = false;
				body.ragdoll.give = 1F / STUMBLE_TICKS;
				body.ragdoll.mayFall = true;
				body.ragdoll.fade = 1F;
			}
		} else if (!dead && body.down <= 0 && body.rise < 0F) {
			// still alive and still up: it stumbles
			body.stagger = 16 + random.nextInt(8);
			if (body.ragdoll != null) body.ragdoll.homing = false;
			if (body.tumble != null) body.tumble.fade = 1F;
		}
		// a shot in the head or an explosion that kills switches it right off, no staggering about
		if (dead) body.limp = blast || (body.person && part == HEAD);

		body.dry = dry;
		// stuff with no blood in it (skeletons, golems...) just loses bits of itself
		if (dry) {
			BloodParticle.gibs(level, BloodParticle.GIB_BONE, dead || blast ? 5 : 1, at.x, at.y, at.z, way, 0.25);
			return;
		}
		// the wound itself gets worked out the next time the body is drawn (resolve), thats when its
		// known where every box of the model is. works the same on every kind of mob
		boolean wounds = !body.baby;
		float back = blast ? 1.5F : 0.75F;      // start the bullets line a bit before the body so it comes in from outside
		float[] ray = {m[0] / 16F - d[0] * back, m[1] / 16F - d[1] * back, m[2] / 16F - d[2] * back, d[0], d[1], d[2]};
		if (wounds && body.shots.size() < 8) {
			// a body thats already a ragdoll isnt stood where the maths above thinks it is: the hole
			// gets worked out from the real line of the bullet thru the body however its lying
			if (lying) body.shots.add(new Shot(new float[] {(float) at.x, (float) at.y, (float) at.z, (float) way.x, (float) way.y, (float) way.z}, flags, at, way, true));
			else body.shots.add(new Shot(ray, flags, at, way, false));
		}
		if (blast) {
			BloodParticle.gibs(level, BloodParticle.GIB_MEAT, dead ? 7 : 2, at.x, at.y, at.z, way.add(0, 0.6, 0), 0.4);
			if (dead) {
				BloodParticle.gibs(level, BloodParticle.GIB_BONE, 3, at.x, at.y, at.z, way.add(0, 0.6, 0), 0.4);
				if (wounds && body.person) {
					// blown apart: 1 to 3 arms and legs get torn off and thrown, sometimes the whole head too
					for (int i = 0, lost = 1 + random.nextInt(3); i < lost; i++) body.tear[R_ARM + random.nextInt(4)] = fling(random, way, 0.3);
					if (random.nextInt(3) == 0) body.tear[HEAD] = fling(random, way, 0.3);
				}
			}
			return;
		}
		BloodParticle.gibs(level, BloodParticle.GIB_MEAT, ball ? 2 : 1, at.x, at.y, at.z, way, 0.3);
		if (!wounds || !body.person || body.gone[part]) return;
		if (dead && part == HEAD && (ball || heavy)) {
			// the top of the head is gone
			body.gone[HEAD] = true;
			Vec3 up = way.add(0, 0.9, 0);
			BloodParticle.gibs(level, BloodParticle.GIB_BRAIN, 6, at.x, at.y + 0.15, at.z, up, 0.34);
			BloodParticle.gibs(level, BloodParticle.GIB_BONE, 3, at.x, at.y + 0.15, at.z, up, 0.38);
		} else if (dead && heavy && part >= R_ARM) {
			// a face full of shot takes the arm or leg clean off
			body.tear[part] = fling(random, way, 0.22);
			BloodParticle.gibs(level, BloodParticle.GIB_MEAT, 4, at.x, at.y, at.z, way, 0.35);
			BloodParticle.gibs(level, BloodParticle.GIB_BONE, 2, at.x, at.y, at.z, way, 0.35);
		}
	}

	// ---- somebody fired: did any of it go thru a body thats lying on the floor ----
	// the server doesnt know where the ragdolls are lying (every players game has them a bit
	// different) so it just says where the bullets went and this checks them against the bodies here.
	// a body thats hit jumps from it, bleeds, throws a chunk and gets a new hole
	public static void ray(GoreRayPayload shot) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) return;
		Vec3 from = new Vec3(shot.x(), shot.y(), shot.z());
		int bled = 0;
		for (int i = 0; i + 2 < shot.ends().length; i += 3) {
			Vec3 line = new Vec3(shot.ends()[i], shot.ends()[i + 1], shot.ends()[i + 2]).subtract(from);
			double reach = line.length();
			if (reach < 0.01) continue;
			Vec3 way = line.scale(1 / reach);
			// the nearest body the line goes thru
			Body struck = null;
			double first = Double.MAX_VALUE;
			int part = BODY;
			int[] which = new int[1];
			for (Map.Entry<Integer, Body> entry : BODIES.entrySet()) {
				Body body = entry.getValue();
				if (!(level.getEntity(entry.getKey()) instanceof LivingEntity entity) || !entity.isDeadOrDying()) continue;
				double at = -1;
				if (body.ragdoll != null) {
					at = body.ragdoll.shotBy(from, way, reach, which);
				} else if (body.tumble != null) {
					at = body.tumble.shotBy(from, way, reach);
					which[0] = BODY;
				}
				if (at >= 0 && at < first) {
					first = at;
					struck = body;
					part = which[0];
				}
			}
			if (struck == null) continue;
			Vec3 at = from.add(way.scale(first));
			Vec3 push = way.scale(shot.ball() ? 0.2 : 0.07).add(0, shot.ball() ? 0.07 : 0.03, 0);
			if (struck.ragdoll != null) struck.ragdoll.shove(part, push);
			else struck.tumble.jolt(push.scale(1.6));
			if (struck.dry) {
				BloodParticle.gibs(level, BloodParticle.GIB_BONE, 1, at.x, at.y, at.z, way, 0.2);
				continue;
			}
			// blood: a proper burst for the first few pellets, the rest just a chunk
			if (bled++ < 4) {
				Vec3 spray = way.scale(-1).add(0, 0.5, 0).normalize().scale(shot.ball() ? 3 : 2);     // the length is the kind of burst (BloodParticle.Burst)
				level.addParticle(GunParticles.BLOOD_BURST, at.x, at.y, at.z, spray.x, spray.y, spray.z);
			}
			BloodParticle.gibs(level, BloodParticle.GIB_MEAT, 1, at.x, at.y, at.z, way.scale(-1).add(0, 0.6, 0), 0.2);
			if (!struck.baby && struck.shots.size() < 8) {
				struck.shots.add(new Shot(new float[] {(float) from.x, (float) from.y, (float) from.z, (float) way.x, (float) way.y, (float) way.z},
						GoreHitPayload.DEAD | (shot.ball() ? GoreHitPayload.BALL : 0), at, way, true));
			}
		}
	}

	// which way a torn off bit gets thrown: the way the hit was going, up a bit, and off to a side
	private static Vec3 fling(RandomSource random, Vec3 way, double hard) {
		return way.add(random.nextGaussian() * 0.5, 0.5 + random.nextDouble() * 0.6, random.nextGaussian() * 0.5).normalize().scale(hard * (0.7 + random.nextDouble() * 0.6));
	}

	// ---- drawing ----

	// minecraft just worked out how its going to draw this body (mixin/LivingEntityRendererMixin)
	public static void extract(LivingEntity entity, LivingEntityRenderState state) {
		Body body = BODIES.computeIfAbsent(entity.getId(), id -> new Body());
		FRAMES.put(state, body);
		body.x = state.x;
		body.y = state.y;
		body.z = state.z;
		body.bodyRot = state.bodyRot;
		body.scale = state.scale <= 0 ? 1F : state.scale;
		body.baby = state.isBaby;
		body.partial = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
		if ((body.ragdoll != null || body.tumble != null) && entity.isDeadOrDying()) {
			// its a ragdoll: no tipping over sideways, and its not red the whole time its lying there
			state.deathTime = 0F;
			state.hasRedOverlay = entity.hurtTime > 0;
			state.isFullyFrozen = false;       // frozen mobs shiver, a body doesnt
		}
	}

	// right after minecraft posed a person shaped model (mixin/HumanoidModelMixin): bits that are gone
	// shrink to a stump, and a ragdoll goes where its points are. gives true if its a ragdoll
	public static boolean pose(HumanoidModel<?> model, HumanoidRenderState state) {
		Body body = FRAMES.get(state);
		if (body == null) return false;
		if (body.gone[HEAD]) model.head.yScale = HEAD_LEFT;
		if (body.ragdoll == null) return false;
		body.ragdoll.apply(model, body.x, body.y, body.z, body.bodyRot, body.scale, body.partial);
		return true;
	}

	// minecraft is drawing a body rn and the pose stack is set up for its model (mixin/LivingEntityRendererMixin)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static void submit(Object model, LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
		Body body = FRAMES.get(state);
		if (body == null) return;
		body.drawn = true;      // its been on screen, so its known now if its person shaped or not
		if (!(model instanceof Model any)) return;
		HumanoidModel person = model instanceof HumanoidModel && state instanceof HumanoidRenderState ? (HumanoidModel) model : null;
		// endermen, giants and armor stands use the person model too but theyre not the same shape
		String name = model.getClass().getSimpleName();
		body.person = person != null && !name.contains("Enderman") && !name.contains("Giant") && !name.contains("ArmorStand");
		if (state.isInvisible) return;
		boolean anything = !body.marks.isEmpty() || !body.shots.isEmpty();
		for (boolean gone : body.gone) anything |= gone;
		Ragdoll doll = body.person ? body.ragdoll : null;
		for (int part = 0; doll != null && part < PARTS; part++) anything |= doll.off[part];
		if (!anything) return;
		// the model is shared by every mob of its kind, pose it as THIS one to find where its parts are
		any.setupAnim(state);
		flop(any, state);
		int light = state.lightCoords;
		if (!body.shots.isEmpty()) {
			resolve(body, any, poseStack);
			body.shots.clear();
		}
		if (body.dirty) carve(body);
		if (!body.marks.isEmpty()) {
			any.root().visit(poseStack, (pose, path, index, cube) -> {
				Face[] faces = body.carves.get(cube);
				if (faces == null) return;
				for (Face face : faces) {
					if (face != null && face.cavity) cavity(poseStack, collector, body, face, light);
				}
				for (Mark mark : body.marks) {
					if (mark.guts() && mark.cube() == cube) rope(poseStack, collector, mark, light);
				}
			});
		}
		if (!body.person) return;
		ModelPart[] parts = {person.head, person.body, person.rightArm, person.leftArm, person.rightLeg, person.leftLeg};
		// whats left where something got taken off: brain in the open head, bone and meat on a stump
		if (body.gone[HEAD]) quad(parts[HEAD], poseStack, collector, BRAIN_TOP, 1, -1, 0, -8, 0, 4, light, 0.1F);
		if (doll == null) return;
		for (int part = 0; part < PARTS; part++) {
			if (!doll.off[part]) continue;
			// where it came off the body: raw meat and the bone sticking out of it
			float[] socket = SOCKET[part];
			int axis = (int) socket[0], side = (int) socket[1];
			quad(parts[BODY], poseStack, collector, STUMP, axis, side, socket[2], socket[3], socket[4], 2, light, 0.1F);
			float[] nub = {socket[2], socket[3], socket[4]};
			nub[axis] += side * 1.1F;
			cube(parts[BODY], poseStack, collector, nub[0], nub[1], nub[2], light);
			// and the end of the bit that came off, same
			float[] box = BOX[part];
			float middle = (box[0] + box[3]) / 2, end = part == HEAD ? 0 : box[1];
			quad(parts[part], poseStack, collector, STUMP, 1, part == HEAD ? 1 : -1, middle, end, 0, part == HEAD ? 3 : 2, light, 0.1F);
			cube(parts[part], poseStack, collector, middle, end + (part == HEAD ? 1.1F : -1.1F), 0, light);
			// the guts its still hanging by
			if (doll.roped[part]) {
				float[][] line = doll.drawnRope[part];
				for (int i = 0; i < line.length - 1; i++) strip(poseStack, collector, line[i], line[i + 1], light);
			}
		}
	}

	// where each bit joins the body, in the bodys own pixels: {which axis the cut faces, which way, x, y, z}
	private static final float[][] SOCKET = {{1, -1, 0, 0, 0}, {0, 0, 0, 0, 0}, {0, -1, -4, 2, 0}, {0, 1, 4, 2, 0}, {1, 1, -2, 12, 0}, {1, 1, 2, 12, 0}};

	// a little block of bone
	private static void cube(ModelPart part, PoseStack poseStack, SubmitNodeCollector collector, float x, float y, float z, int light) {
		float half = 0.7F;
		for (int axis = 0; axis < 3; axis++) {
			for (int side = -1; side <= 1; side += 2) {
				float[] at = {x, y, z};
				at[axis] += side * half;
				quad(part, poseStack, collector, BONE, axis, side, at[0], at[1], at[2], half, light, 0F);
			}
		}
	}

	// 1 piece of the rope of guts from a to b (model pixels). its 2 flat strips crossed over each
	// other so it looks round from every side
	private static void strip(PoseStack poseStack, SubmitNodeCollector collector, float[] a, float[] b, int light) {
		float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
		float far = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
		if (far < 0.05F) return;
		dx /= far;
		dy /= far;
		dz /= far;
		// 2 directions square to the rope and to each other
		float[] one = Math.abs(dy) > 0.9F ? new float[] {1, 0, 0} : new float[] {0, 1, 0};
		float ux = dy * one[2] - dz * one[1], uy = dz * one[0] - dx * one[2], uz = dx * one[1] - dy * one[0];
		float ul = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
		ux /= ul;
		uy /= ul;
		uz /= ul;
		float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux;
		float wide = 1.25F;
		float[][] across = {{ux * wide, uy * wide, uz * wide}, {vx * wide, vy * wide, vz * wide}};
		collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(GUT), (last, buffer) -> {
			for (float[] w : across) {
				float[][] corners = {{a[0] - w[0], a[1] - w[1], a[2] - w[2], 0, 0}, {a[0] + w[0], a[1] + w[1], a[2] + w[2], 1, 0},
						{b[0] + w[0], b[1] + w[1], b[2] + w[2], 1, 1}, {b[0] - w[0], b[1] - w[1], b[2] - w[2], 0, 1}};
				for (float[] p : corners) {
					buffer.addVertex(last, p[0] / 16F, p[1] / 16F, p[2] / 16F)
							.setColor(-1)
							.setUv(p[3], p[4])
							.setOverlay(OverlayTexture.NO_OVERLAY)
							.setLight(light)
							.setNormal(last, 0, -1, 0);
				}
			}
		});
	}

	// ---- floppy legs for mobs that arent person shaped ----
	// the body of a pig or a cow tumbles as 1 stiff box, but its legs (arms, wings, tail) hang off it
	// loose: each 1 is a little pendulum. it wants to hang straight down, but not thru the floor, so
	// on a body lying on its side the legs end up flopped out flat on the ground. they lag behind
	// when the body spins and swing a bit before they settle
	private record Limb(String path, ModelPart part, Vector3f axis, float length) {}

	private static final Map<Object, List<Limb>> LIMBS = new WeakHashMap<>();

	// which parts of this model are legs and that, by what theyre called. axis = which way the leg
	// goes from where its joined on (its different for every mob, spider legs go sideways)
	private static List<Limb> limbs(Model<?> model) {
		List<Limb> all = new ArrayList<>();
		Function<String, ModelPart> lookup = model.root().createPartLookup();
		model.root().visit(new PoseStack(), (pose, path, index, cube) -> {
			if (index != 0) return;
			String name = path.substring(path.lastIndexOf('/') + 1), lower = name.toLowerCase();
			if (!(lower.contains("leg") || lower.contains("wing") || lower.contains("tail") || (lower.contains("arm") && !lower.equals("arms")))) return;
			ModelPart part = lookup.apply(name);
			if (part == null) return;
			Vector3f middle = new Vector3f((cube.minX + cube.maxX) / 2, (cube.minY + cube.maxY) / 2, (cube.minZ + cube.maxZ) / 2);
			float length = middle.length() * 2;
			if (length < 2F) return;
			all.add(new Limb(path, part, middle.normalize(), length));
		});
		return all;
	}

	// right after minecraft posed a model (mixin/ModelFeatureRendererMixin): if its a tumbling mob, flop its legs
	public static void flop(Object posed, Object state) {
		Body body = FRAMES.get(state);
		ClientLevel level = Minecraft.getInstance().level;
		if (body == null || body.tumble == null || body.person || body.turn == null || level == null || !(posed instanceof Model<?> model)) return;
		List<Limb> limbs = LIMBS.computeIfAbsent(model, m -> limbs(model));
		if (limbs.isEmpty()) return;
		// where every part is rn, in the models own space
		Map<String, Matrix4f> poses = new HashMap<>();
		model.root().visit(new PoseStack(), (pose, path, index, cube) -> {
			if (index == 0) poses.put(path, new Matrix4f(pose.pose()));
		});
		// a model gets drawn a few times a frame, the swinging only moves on once per tick
		// (counted by the bodys own ticks. the worlds clock gets set back by the server now and then and the legs twitched)
		int steps = Math.max(0, Math.min(3, body.limbAge - body.limbSeen));
		body.limbSeen = body.limbAge;
		float fade = Math.max(0F, Math.min(1F, body.tumble.fade));
		// the models directions -> the worlds directions (how the box is turned, which way the mob faces, minecrafts flip)
		Matrix3f world = new Matrix3f().rotation(body.turn).rotateY((float) Math.toRadians(180 - body.bodyRot)).scale(-1, -1, 1);
		Matrix3f back = world.transpose(new Matrix3f());
		for (Limb limb : limbs) {
			Matrix4f pose = poses.get(limb.path());
			if (pose == null) continue;
			Quaternionf turned = pose.getNormalizedRotation(new Quaternionf());
			Vector3f points = turned.transform(new Vector3f(limb.axis()));          // which way the leg points rn, model space
			Vector3f pointsWorld = world.transform(new Vector3f(points));
			float[] st = body.limbs.get(limb.path());
			if (st == null) {
				st = new float[] {pointsWorld.x, pointsWorld.y, pointsWorld.z, 0, 0, 0, pointsWorld.x, pointsWorld.y, pointsWorld.z};
				body.limbs.put(limb.path(), st);
			}
			// how far down it can hang before its foot is in the floor
			Vector3f joint = pose.transformPosition(new Vector3f());
			float jointY = (float) body.y + body.liftY + world.transform(new Vector3f(joint.x, joint.y - 1.501F, joint.z)).y * body.scale;
			float drop = Math.max(-1F, Math.min(0.3F, (body.floor + 0.06F - jointY) / (limb.length() / 16F * body.scale)));
			Vector3f want = new Vector3f(0, -1, 0);
			if (drop > -0.999F) {
				// cant hang straight down: it lies out along the floor, the way its already pointing
				float hx = st[0], hz = st[2], flat = (float) Math.sqrt(hx * hx + hz * hz);
				if (flat < 0.05F) {
					hx = pointsWorld.x;
					hz = pointsWorld.z;
					flat = (float) Math.sqrt(hx * hx + hz * hz);
				}
				if (flat < 0.05F) {
					hx = 1;
					hz = 0;
					flat = 1;
				}
				float out = (float) Math.sqrt(1 - drop * drop);
				want.set(hx / flat * out, drop, hz / flat * out);
			}
			for (int i = 0; i < steps; i++) {
				// a springy pull toward where it wants to hang, so it overshoots and swings a bit
				float lengthSq = 0;
				for (int k = 0; k < 3; k++) {
					st[6 + k] = st[k];
					st[3 + k] = (st[3 + k] + (want.get(k) - st[k]) * 0.22F) * 0.82F;
					st[k] += st[3 + k];
					lengthSq += st[k] * st[k];
				}
				float length = (float) Math.sqrt(lengthSq);
				if (length > 1.0E-4F) for (int k = 0; k < 3; k++) st[k] /= length;
			}
			Vector3f hangs = new Vector3f(st[6] + (st[0] - st[6]) * body.partial, st[7] + (st[1] - st[7]) * body.partial, st[8] + (st[2] - st[8]) * body.partial);
			if (hangs.lengthSquared() < 1.0E-6F) continue;
			back.transform(hangs.normalize());
			// turn the part so it points that way (the shortest turn from where it points now), then work
			// out what that is as the 3 angles a model part is turned by
			// (when it has to turn nearly all the way round theres loads of ways to do it and it picked a
			// different 1 every frame: then it always goes round the mobs side to side line)
			Quaternionf whole = new Quaternionf();
			if (points.dot(hangs) < -0.9F) {
				Vector3f round = new Vector3f(1, 0, 0);
				round.sub(new Vector3f(points).mul(round.dot(points)));
				if (round.lengthSquared() < 0.01F) round.set(0, 0, 1).sub(new Vector3f(points).mul(points.z));
				round.normalize();
				Vector3f third = new Vector3f(round).cross(points);
				whole.rotationAxis((float) Math.atan2(hangs.dot(third), hangs.dot(points)), round);
			} else {
				whole.rotationTo(points, hangs);
			}
			Quaternionf swing = new Quaternionf().slerp(whole, fade);
			ModelPart part = limb.part();
			Quaternionf local = new Quaternionf().rotationZYX(part.zRot, part.yRot, part.xRot);
			Quaternionf parent = new Quaternionf(turned).mul(new Quaternionf(local).invert());
			Vector3f angles = new Quaternionf(parent).invert().mul(swing).mul(turned).getEulerAnglesZYX(new Vector3f());
			part.xRot = angles.x;
			part.yRot = angles.y;
			part.zRot = angles.z;
		}
	}

	// a mob thats not person shaped is being drawn (mixin/LivingEntityRendererMixin): if its tumbling,
	// move and turn the whole thing to how its box is lying
	public static void tumble(LivingEntityRenderState state, PoseStack poseStack) {
		Body body = FRAMES.get(state);
		if (body == null || body.tumble == null) return;
		double[] lie = new double[13];
		body.tumble.lie(lie, body.partial);
		float f = Math.max(0F, Math.min(1F, body.tumble.fade)), s = body.scale;
		poseStack.translate((lie[0] - body.x) * f / s, (lie[1] - body.y) * f / s, (lie[2] - body.z) * f / s);
		Quaternionf turned = new Quaternionf().setFromNormalized(new Matrix3f(
				new Vector3f((float) lie[3], (float) lie[4], (float) lie[5]), new Vector3f((float) lie[6], (float) lie[7], (float) lie[8]),
				new Vector3f((float) lie[9], (float) lie[10], (float) lie[11])));
		body.turn = new Quaternionf().slerp(turned, f);
		body.liftY = (float) ((lie[1] - body.y) * f);
		body.floor = (float) lie[12];
		poseStack.rotate(body.turn);
	}

	// ---- working out where a hit lands on a model ----
	// every box of the model gets checked against the bullets line. the first box it goes into gets
	// the hole, the face it went in thru and the face it came out of both come out of the same maths
	private static void resolve(Body body, Model<?> model, PoseStack poseStack) {
		Matrix4f root = new Matrix4f(poseStack.last().pose());
		Function<String, ModelPart> lookup = model.root().createPartLookup();
		List<Box> boxes = new ArrayList<>(), every = new ArrayList<>();
		body.dirty = true;
		RESOLVING = boxes;
		EVERY = every;
		model.root().visit(poseStack, (pose, path, index, cube) -> {
			// bits that arent being drawn dont count
			for (String name : path.split("/")) {
				ModelPart part = name.isEmpty() ? null : lookup.apply(name);
				if (part != null && !part.visible) return;
			}
			// how big the box really is (overlay layers like hats and jackets are puffed out a bit)
			float[] box = {cube.minX, cube.minY, cube.minZ, cube.maxX, cube.maxY, cube.maxZ};
			for (ModelPart.Polygon polygon : cube.polygons) {
				for (ModelPart.Vertex v : polygon.vertices()) {
					box[0] = Math.min(box[0], v.x());
					box[1] = Math.min(box[1], v.y());
					box[2] = Math.min(box[2], v.z());
					box[3] = Math.max(box[3], v.x());
					box[4] = Math.max(box[4], v.y());
					box[5] = Math.max(box[5], v.z());
				}
			}
			Box found = new Box(path, cube, new Matrix4f(pose.pose()).invert().mul(root), box);
			every.add(found);
			// a nose thats already fallen off isnt there to get hit
			if (body.noses.contains(cube)) return;
			// flat things (hat brims, wings, fins) are no good for holes
			if (box[3] - box[0] < 1.5F || box[4] - box[1] < 1.5F || box[5] - box[2] < 1.5F) return;
			boxes.add(found);
		});
		if (boxes.isEmpty()) return;
		ClientLevel level = Minecraft.getInstance().level;
		for (Shot shot : body.shots) {
			int flags = shot.flags();
			boolean dead = (flags & GoreHitPayload.DEAD) != 0, blast = (flags & GoreHitPayload.BLAST) != 0, heavy = (flags & GoreHitPayload.HEAVY) != 0,
					ball = (flags & GoreHitPayload.BALL) != 0;
			// a line in the worlds space (a body on the floor got shot) gets turned into the models space
			// first: back thru however the body is lying. the pose stack is set up from the camera
			float[] local = null;
			if (shot.world()) {
				Vec3 camera = Minecraft.getInstance().gameRenderer.mainCamera().position();
				Matrix4f back = new Matrix4f(root).invert();
				Vector3f o = back.transformPosition(new Vector3f((float) (shot.ray()[0] - camera.x), (float) (shot.ray()[1] - camera.y), (float) (shot.ray()[2] - camera.z)));
				Vector3f d = back.transformDirection(new Vector3f(shot.ray()[3], shot.ray()[4], shot.ray()[5])).normalize();
				// start it just before the spot that got hit, not way back at the gun
				Vector3f near = back.transformPosition(new Vector3f((float) (shot.at().x - camera.x), (float) (shot.at().y - camera.y), (float) (shot.at().z - camera.z)));
				o.set(near).sub(new Vector3f(d).mul(0.75F));
				local = new float[] {o.x, o.y, o.z, d.x, d.y, d.z};
			}
			Box hit = null;
			float[] in = null, out = null;
			int inAxis = 0, inSide = 0, outAxis = 0, outSide = 0;
			float first = Float.MAX_VALUE, nearest = Float.MAX_VALUE;
			Box near = null;
			float[] nearAt = null, nearWay = null;
			for (Box box : boxes) {
				float[] b = box.box();
				float[] ray = shot.world() ? local : shot.ray();
				Vector3f o = box.toLocal().transformPosition(new Vector3f(ray[0], ray[1], ray[2])).mul(16F);
				Vector3f d = box.toLocal().transformDirection(new Vector3f(ray[3], ray[4], ray[5])).mul(16F);
				float[] from = {o.x, o.y, o.z}, way = {d.x, d.y, d.z};
				// the line against the 3 pairs of faces: it gets in thru the LAST near face and out thru the FIRST far face
				float enter = -Float.MAX_VALUE, leave = Float.MAX_VALUE;
				int enterAxis = 0, leaveAxis = 0;
				boolean missed = false;
				for (int i = 0; i < 3 && !missed; i++) {
					if (Math.abs(way[i]) < 1.0E-6F) {
						missed = from[i] < b[i] || from[i] > b[i + 3];
						continue;
					}
					float t1 = (b[i] - from[i]) / way[i], t2 = (b[i + 3] - from[i]) / way[i];
					if (Math.min(t1, t2) > enter) {
						enter = Math.min(t1, t2);
						enterAxis = i;
					}
					if (Math.max(t1, t2) < leave) {
						leave = Math.max(t1, t2);
						leaveAxis = i;
					}
				}
				if (!missed && enter <= leave && leave > 0 && enter < first) {
					first = enter;
					hit = box;
					inAxis = enterAxis;
					inSide = way[enterAxis] > 0 ? -1 : 1;
					outAxis = leaveAxis;
					outSide = way[leaveAxis] > 0 ? 1 : -1;
					in = new float[] {from[0] + way[0] * enter, from[1] + way[1] * enter, from[2] + way[2] * enter};
					out = new float[] {from[0] + way[0] * leave, from[1] + way[1] * leave, from[2] + way[2] * leave};
				}
				// for when it misses everything (the hit box is bigger than the model): the box it passes closest to
				float along = 0, len = 0;
				for (int i = 0; i < 3; i++) {
					along += ((b[i] + b[i + 3]) / 2 - from[i]) * way[i];
					len += way[i] * way[i];
				}
				along = len < 1.0E-9F ? 0 : along / len;
				float gap = 0;
				for (int i = 0; i < 3; i++) {
					float off = from[i] + way[i] * along - (b[i] + b[i + 3]) / 2;
					gap += off * off;
				}
				if (gap < nearest) {
					nearest = gap;
					near = box;
					nearAt = new float[] {from[0] + way[0] * along, from[1] + way[1] * along, from[2] + way[2] * along};
					nearWay = way;
				}
			}
			if (hit == null) {
				hit = near;
				in = nearAt;
				out = nearAt.clone();
				inAxis = Math.abs(nearWay[0]) > Math.abs(nearWay[2]) ? (Math.abs(nearWay[0]) > Math.abs(nearWay[1]) ? 0 : 1) : (Math.abs(nearWay[2]) > Math.abs(nearWay[1]) ? 2 : 1);
				inSide = nearWay[inAxis] > 0 ? -1 : 1;
				outAxis = inAxis;
				outSide = -inSide;
			}
			boolean head = hit.path().toLowerCase().contains("head");
			float[] b = hit.box();
			// is the face it went in thru big enough to open up (a chest, not an arm)
			int ua = inAxis == 0 ? 2 : 0, va = inAxis == 1 ? 2 : 1;
			boolean big = b[ua + 3] - b[ua] >= 6 && b[va + 3] - b[va] >= 6;
			if (blast) {
				if (!dead) {
					add(body, hit, inAxis, inSide, in, 2.5F, EXIT_FLESH, false);
					continue;
				}
				// blown up: opened up on the side the blast came from, and half the time no face left
				belly(body, level, shot, big ? hit : torso(boxes, hit), inAxis, inSide, in);
				if (level != null && level.getRandom().nextBoolean()) face(body, level, shot, boxes, hit);
				continue;
			}
			// where it went in: a hole
			add(body, hit, inAxis, inSide, in, 1.5F, ENTRY, false);
			// a ball goes right thru: the hole out the back is way bigger and u see whats inside
			// a head shot is the same: a little hole where it went in, a big 1 out the back with the brain showing
			if (ball || (head && dead)) add(body, hit, outAxis, outSide, out, head ? 3.5F : big ? 2.5F : 2F, head ? EXIT_BRAIN : big ? EXIT_RIBS : EXIT_FLESH, false);
			if (!dead) continue;
			if (head) {
				// the whole head only gets wrecked (skull all the way round) by a shotgun blast to it, not by 1 ball
				if (heavy && !ball) face(body, level, shot, boxes, hit);
			} else if (ball || heavy) {
				// the chest opens up. if it went in thru something small (an arm across the chest) its the body behind it that opens
				Box chest = big ? hit : torso(boxes, hit);
				float[] cb = chest.box();
				if (chest == hit) {
					belly(body, level, shot, chest, inAxis, inSide, in);
				} else {
					// which face of the body the bullet was coming at (its turned different to the arm)
					Vector3f d = chest.toLocal().transformDirection(new Vector3f(shot.ray()[3], shot.ray()[4], shot.ray()[5]));
					float[] w = {d.x, d.y, d.z};
					int axis = Math.abs(w[0]) > Math.abs(w[2]) ? (Math.abs(w[0]) > Math.abs(w[1]) ? 0 : 1) : (Math.abs(w[2]) > Math.abs(w[1]) ? 2 : 1);
					int cu = axis == 0 ? 2 : 0, cv = axis == 1 ? 2 : 1;
					if (cb[cu + 3] - cb[cu] >= 6 && cb[cv + 3] - cb[cv] >= 6) {
						belly(body, level, shot, chest, axis, w[axis] > 0 ? -1 : 1, new float[] {(cb[0] + cb[3]) / 2, (cb[1] + cb[4]) / 2, (cb[2] + cb[5]) / 2});
					}
				}
			}
		}
	}

	// the main box of the body, if this model has 1 thats called that
	private static Box torso(List<Box> boxes, Box other) {
		for (Box box : boxes) {
			String path = box.path().toLowerCase();
			if (path.endsWith("/body") || path.endsWith("/torso")) return box;
		}
		return other;
	}

	private static List<Box> RESOLVING = List.of();     // every box of the model thats being worked on rn that can get holes
	private static List<Box> EVERY = List.of();         // and all of them, the flat little 1s too

	// overlay boxes (hat, jacket, sleeves) sit right over the real 1, a hair bigger. gives the whole
	// stack this box is in, the smallest (the real body) first
	private static List<Box> stack(Box box) {
		List<Box> all = new ArrayList<>();
		for (Box other : RESOLVING) {
			boolean same = other.toLocal().equals(box.toLocal(), 1.0E-3F);
			for (int i = 0; same && i < 6; i++) same = Math.abs(other.box()[i] - box.box()[i]) <= 1.01F;
			if (same) all.add(other);
		}
		if (all.isEmpty()) all.add(box);
		all.sort((x, y) -> Float.compare(x.box()[3] - x.box()[0], y.box()[3] - y.box()[0]));
		return all;
	}

	// put a wound on a face of a box, lined up with the mobs pixels and all of it on the face
	private static void add(Body body, Box box, int axis, int side, float[] at, float half, Identifier texture, boolean guts) {
		List<Box> stack = stack(box);
		float[] b = stack.get(0).box();
		int ua = axis == 0 ? 2 : 0, va = axis == 1 ? 2 : 1;
		// if its too big for the face it shrinks
		half = Math.min(half, Math.min((b[ua + 3] - b[ua]) / 2, (b[va + 3] - b[va]) / 2));
		float[] c = at.clone();
		c[axis] = side > 0 ? b[axis + 3] : b[axis];
		c[ua] = Math.max(b[ua] + half, Math.min(b[ua + 3] - half, b[ua] + Math.round(c[ua] - b[ua] - half) + half));
		c[va] = Math.max(b[va] + half, Math.min(b[va + 3] - half, b[va] + Math.round(c[va] - b[va] - half) + half));
		if (body.marks.size() >= MOST_WOUNDS) body.marks.remove(0);
		body.dirty = true;
		body.marks.add(new Mark(stack.get(0).cube(), b, stack.subList(1, stack.size()), axis, side, c[0], c[1], c[2], half, half, texture, guts));
	}

	// the belly opens up: ribs, organs and the intestines hanging out of it, and some of it on the floor
	private static void belly(Body body, ClientLevel level, Shot shot, Box box, int axis, int side, float[] at) {
		if (body.belly) return;
		body.belly = true;
		float[] b = box.box();
		// in the middle of the face, a bit below where it got hit
		float[] middle = {(b[0] + b[3]) / 2, (b[1] + b[4]) / 2, (b[2] + b[5]) / 2};
		for (int i = 0; i < 3; i++) middle[i] = (middle[i] + at[i]) / 2;
		add(body, box, axis, side, middle, 3.5F, BELLY, true);
		if (level == null) return;
		Vec3 at3 = shot.at(), way = shot.way().scale(-0.4).add(0, 0.3, 0);
		BloodParticle.gibs(level, BloodParticle.GIB_GUT, 3, at3.x, at3.y, at3.z, way, 0.16);
		BloodParticle.gibs(level, BloodParticle.GIB_ORGAN, 2, at3.x, at3.y, at3.z, way, 0.2);
	}

	// the face gets wrecked: the whole front of the head becomes skull, teeth, meat and brain
	private static void face(Body body, ClientLevel level, Shot shot, List<Box> boxes, Box hit) {
		if (body.face) return;
		// the biggest box of the head (thats the head itself, or its hat layer which sits right over it)
		Box head = null;
		float most = 0;
		for (Box box : boxes) {
			if (!box.path().toLowerCase().contains("head")) continue;
			float[] b = box.box();
			float size = (b[3] - b[0]) * (b[4] - b[1]) * (b[5] - b[2]);
			if (size > most) {
				most = size;
				head = box;
			}
		}
		if (head == null) return;
		body.face = true;
		// which of its faces is the front: the 1 looking out the front of the model
		Vector3f front = head.toLocal().transformDirection(new Vector3f(0, 0, -1));
		float[] f = {front.x, front.y, front.z};
		int axis = Math.abs(f[0]) > Math.abs(f[2]) ? (Math.abs(f[0]) > Math.abs(f[1]) ? 0 : 1) : (Math.abs(f[2]) > Math.abs(f[1]) ? 2 : 1);
		int side = f[axis] > 0 ? 1 : -1;
		List<Box> stack = stack(head);
		float[] b = stack.get(0).box();
		int ua = axis == 0 ? 2 : 0, va = axis == 1 ? 2 : 1;
		float[] c = {(b[0] + b[3]) / 2, (b[1] + b[4]) / 2, (b[2] + b[5]) / 2};
		c[axis] = side > 0 ? b[axis + 3] : b[axis];
		// first in the list so the bullet holes go on top of it
		body.marks.add(0, new Mark(stack.get(0).cube(), b, stack.subList(1, stack.size()), axis, side, c[0], c[1], c[2],
				(b[ua + 3] - b[ua]) / 2, (b[va + 3] - b[va]) / 2, FACE, false));
		// and the rest of the head, all the way round: both sides, the back and the top are cracked
		// skull with the meat and brain showing, so its a wrecked head from wherever u look at it
		// (not underneath, thats the neck)
		Vector3f up = head.toLocal().transformDirection(new Vector3f(0, -1, 0));
		float[] u = {up.x, up.y, up.z};
		for (int a = 0; a < 3; a++) {
			for (int s = -1; s <= 1; s += 2) {
				if (a == axis && s == side) continue;
				boolean under = Math.abs(u[a]) > 0.7F && (u[a] > 0 ? 1 : -1) != s;
				if (under) continue;
				int ub = a == 0 ? 2 : 0, vb = a == 1 ? 2 : 1;
				float[] m = {(b[0] + b[3]) / 2, (b[1] + b[4]) / 2, (b[2] + b[5]) / 2};
				m[a] = s > 0 ? b[a + 3] : b[a];
				body.marks.add(0, new Mark(stack.get(0).cube(), b, stack.subList(1, stack.size()), a, s, m[0], m[1], m[2],
						(b[ub + 3] - b[ub]) / 2, (b[vb + 3] - b[vb]) / 2, SKULL, false));
			}
		}
		// its nose or snout comes off with the face: any box called nose, and any little box that
		// sticks out the front of the head (a pigs snout is just a box on its head). they stop
		// getting drawn (compile) and a chunk drops where it was
		float headSize = (b[3] - b[0]) * (b[4] - b[1]) * (b[5] - b[2]);
		for (Box other : EVERY) {
			if (stack.contains(other) || other == head) continue;
			float[] o = other.box();
			String path = other.path().toLowerCase();
			boolean nose = path.contains("nose") || path.contains("snout");
			if (!nose && other.toLocal().equals(head.toLocal(), 1.0E-3F) && (o[3] - o[0]) * (o[4] - o[1]) * (o[5] - o[2]) < headSize * 0.5F) {
				float middle = (o[axis] + o[axis + 3]) / 2;
				nose = side > 0 ? middle > b[axis + 3] - 0.01F : middle < b[axis] + 0.01F;
			}
			if (nose && body.noses.add(other.cube()) && level != null) {
				Vec3 spot = shot.at();
				BloodParticle.gibs(level, BloodParticle.GIB_MEAT, 2, spot.x, spot.y, spot.z, shot.way().scale(-0.5).add(0, 0.25, 0), 0.14);
			}
		}
		if (level == null) return;
		Vec3 at = shot.at(), way = shot.way().add(0, 0.8, 0);
		BloodParticle.gibs(level, BloodParticle.GIB_BRAIN, 5, at.x, at.y, at.z, way, 0.3);
		BloodParticle.gibs(level, BloodParticle.GIB_BONE, 3, at.x, at.y, at.z, way, 0.34);
	}

	// ---- the holes ----

	// work out which squares of which faces are cut open, from the wounds on the body
	private static void carve(Body body) {
		body.dirty = false;
		body.carves.clear();
		for (int k = 0; k < body.marks.size(); k++) {
			Mark mark = body.marks.get(k);
			Shape shape = SHAPES.get(mark.texture().getPath());
			if (shape == null) continue;
			carve(body, mark.cube(), mark.box(), mark, k, shape, true);
			for (Box over : mark.over()) carve(body, over.cube(), over.box(), mark, k, shape, false);
		}
	}

	private static void carve(Body body, ModelPart.Cube cube, float[] box, Mark mark, int k, Shape shape, boolean cavity) {
		int axis = mark.axis(), ua = axis == 0 ? 2 : 0, va = axis == 1 ? 2 : 1, slot = axis * 2 + (mark.side() > 0 ? 1 : 0);
		Face[] faces = body.carves.computeIfAbsent(cube, c -> new Face[6]);
		Face face = faces[slot];
		if (face == null) {
			face = faces[slot] = new Face();
			face.box = box;
			face.axis = axis;
			face.side = mark.side();
			face.nu = Math.max(1, (int) Math.ceil((box[ua + 3] - box[ua]) / CELL - 1.0E-3F));
			face.nv = Math.max(1, (int) Math.ceil((box[va + 3] - box[va]) / CELL - 1.0E-3F));
			face.owner = new int[face.nu * face.nv];
			java.util.Arrays.fill(face.owner, -1);
			face.top = new float[face.owner.length];
			face.u = new float[face.owner.length];
			face.v = new float[face.owner.length];
		}
		face.cavity |= cavity;
		float[] middle = {mark.x(), mark.y(), mark.z()};
		int n = shape.size();
		for (int j = 0; j < face.nv; j++) {
			for (int i = 0; i < face.nu; i++) {
				// the middle of this square: which pixel of the wound picture is it under
				float tu = (box[ua] + (i + 0.5F) * CELL - (middle[ua] - mark.hu())) / (mark.hu() * 2);
				float tv = (box[va] + (j + 0.5F) * CELL - (middle[va] - mark.hv())) / (mark.hv() * 2);
				if (tu < 0 || tu >= 1 || tv < 0 || tv >= 1) continue;
				int ti = (int) (tu * n), tj = (int) (tv * n);
				float out = shape.out()[tj * n + ti];
				if (out < 0) continue;       // see thru pixel of the wound: the skin stays
				int cell = j * face.nu + i;
				face.owner[cell] = k;
				face.top[cell] = Math.min(-0.2F, out - DEPTH);
				face.u[cell] = (ti + 0.5F) / n;
				face.v[cell] = (tj + 0.5F) / n;
			}
		}
	}

	// the body thats being drawn rn (mixin/ModelFeatureRendererMixin sets it round every model)
	private static Body drawing;

	public static void begin(Object state) {
		drawing = FRAMES.get(state);
		if (drawing != null && drawing.carves.isEmpty()) drawing = null;
	}

	public static void end() {
		drawing = null;
	}

	// minecraft is about to turn 1 box of a model into triangles (mixin/CubeMixin). if this body has
	// holes in that box its done here instead: every face thats got a hole gets drawn as strips of
	// skin that leave the hole squares out. gives true if it was done here
	public static boolean compile(ModelPart.Cube cube, PoseStack.Pose pose, VertexConsumer builder, int light, int overlay, int color) {
		if (drawing == null) return false;
		if (drawing.noses.contains(cube)) return true;      // a nose that fell off: nothing to draw
		Face[] faces = drawing.carves.get(cube);
		if (faces == null) return false;
		Matrix4f matrix = pose.pose();
		Vector3f scratch = new Vector3f();
		float[] centre = {(cube.minX + cube.maxX) / 2, (cube.minY + cube.maxY) / 2, (cube.minZ + cube.maxZ) / 2};
		for (ModelPart.Polygon polygon : cube.polygons) {
			Vector3f normal = pose.transformNormal(polygon.normal(), scratch);
			float nx = normal.x(), ny = normal.y(), nz = normal.z();
			ModelPart.Vertex[] vs = polygon.vertices();
			float[][] at = new float[4][];
			for (int i = 0; i < 4; i++) at[i] = new float[] {vs[i].x(), vs[i].y(), vs[i].z()};
			// which face of the box is this: the axis all 4 corners are level on
			int axis = -1;
			for (int i = 0; i < 3 && axis < 0; i++) {
				if (Math.abs(at[0][i] - at[1][i]) < 1.0E-4F && Math.abs(at[0][i] - at[2][i]) < 1.0E-4F && Math.abs(at[0][i] - at[3][i]) < 1.0E-4F) axis = i;
			}
			Face face = axis < 0 ? null : faces[axis * 2 + (at[0][axis] > centre[axis] ? 1 : 0)];
			if (face == null) {
				// no holes in this face, same as minecraft does it
				for (ModelPart.Vertex vertex : vs) {
					Vector3f p = matrix.transformPosition(vertex.worldX(), vertex.worldY(), vertex.worldZ(), scratch);
					builder.addVertex(p.x(), p.y(), p.z(), color, vertex.u(), vertex.v(), overlay, light, nx, ny, nz);
				}
				continue;
			}
			int ua = axis == 0 ? 2 : 0, va = axis == 1 ? 2 : 1;
			float aMin = Float.MAX_VALUE, aMax = -Float.MAX_VALUE, bMin = Float.MAX_VALUE, bMax = -Float.MAX_VALUE;
			for (float[] p : at) {
				aMin = Math.min(aMin, p[ua]);
				aMax = Math.max(aMax, p[ua]);
				bMin = Math.min(bMin, p[va]);
				bMax = Math.max(bMax, p[va]);
			}
			// where on the skin picture the corners are, so any spot on the face can be worked out
			float u00 = 0, v00 = 0, u10 = 0, v10 = 0, u01 = 0, v01 = 0;
			for (int i = 0; i < 4; i++) {
				boolean low = Math.abs(at[i][ua] - aMin) < 1.0E-4F, up = Math.abs(at[i][va] - bMin) < 1.0E-4F;
				if (low && up) {
					u00 = vs[i].u();
					v00 = vs[i].v();
				} else if (!low && up) {
					u10 = vs[i].u();
					v10 = vs[i].v();
				} else if (low) {
					u01 = vs[i].u();
					v01 = vs[i].v();
				}
			}
			// which way round the corners go (so the new bits face the same way as the old face did)
			boolean flip = (at[1][ua] - at[0][ua]) * (at[2][va] - at[1][va]) - (at[1][va] - at[0][va]) * (at[2][ua] - at[1][ua]) < 0;
			float level = at[0][axis];
			for (int j = 0; j < face.nv; j++) {
				float b0 = Math.max(bMin, face.box[va] + j * CELL), b1 = j == face.nv - 1 ? bMax : Math.min(bMax, face.box[va] + (j + 1) * CELL);
				for (int i = 0; i < face.nu; i++) {
					if (face.owner[j * face.nu + i] >= 0) continue;
					// a run of skin squares in this row becomes 1 strip
					int end = i;
					while (end + 1 < face.nu && face.owner[j * face.nu + end + 1] < 0) end++;
					float a0 = Math.max(aMin, face.box[ua] + i * CELL), a1 = end == face.nu - 1 ? aMax : Math.min(aMax, face.box[ua] + (end + 1) * CELL);
					i = end;
					float[][] corners = {{a0, b0}, {a1, b0}, {a1, b1}, {a0, b1}};
					for (int c = 0; c < 4; c++) {
						float[] corner = corners[flip ? 3 - c : c];
						float s = (corner[0] - aMin) / (aMax - aMin), t = (corner[1] - bMin) / (bMax - bMin);
						float[] p = new float[3];
						p[ua] = corner[0];
						p[va] = corner[1];
						p[axis] = level;
						Vector3f w = matrix.transformPosition(p[0] / 16F, p[1] / 16F, p[2] / 16F, scratch);
						builder.addVertex(w.x(), w.y(), w.z(), color, u00 + s * (u10 - u00) + t * (u01 - u00), v00 + s * (v10 - v00) + t * (v01 - v00),
								overlay, light, nx, ny, nz);
					}
				}
			}
		}
		return true;
	}

	// draw whats down inside the holes of 1 face: every cut square is a little block with its top at
	// the wounds depth there, and walls where the square next to it is higher or is skin
	private static void cavity(PoseStack poseStack, SubmitNodeCollector collector, Body body, Face face, int light) {
		int axis = face.axis, side = face.side, ua = axis == 0 ? 2 : 0, va = axis == 1 ? 2 : 1;
		float level = side > 0 ? face.box[axis + 3] : face.box[axis];
		float[] normal = new float[3];
		normal[axis] = side;
		boolean[] done = new boolean[body.marks.size()];
		int[][] next = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
		for (int owner : face.owner) {
			if (owner < 0 || owner >= done.length || done[owner]) continue;
			done[owner] = true;
			int k = owner;
			// 1 go per wound, cause each wound is its own picture
			collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(body.marks.get(k).texture()), (last, buffer) -> {
				for (int j = 0; j < face.nv; j++) {
					for (int i = 0; i < face.nu; i++) {
						int cell = j * face.nu + i;
						if (face.owner[cell] != k) continue;
						float a0 = face.box[ua] + i * CELL, a1 = Math.min(face.box[ua + 3], a0 + CELL), b0 = face.box[va] + j * CELL, b1 = Math.min(face.box[va + 3], b0 + CELL);
						float top = face.top[cell], u = face.u[cell], v = face.v[cell];
						for (int corner = 0; corner < 4; corner++) {
							float[] p = new float[3];
							p[ua] = corner == 1 || corner == 2 ? a1 : a0;
							p[va] = corner >= 2 ? b1 : b0;
							p[axis] = level + side * top;
							buffer.addVertex(last, p[0] / 16F, p[1] / 16F, p[2] / 16F).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
									.setLight(light).setNormal(last, normal[0], normal[1], normal[2]);
						}
						for (int[] way : next) {
							int ni = i + way[0], nj = j + way[1];
							boolean skin = ni < 0 || nj < 0 || ni >= face.nu || nj >= face.nv || face.owner[nj * face.nu + ni] < 0;
							// up to the skin its the raw edge of the hole (dark red meat). next to a deeper
							// square its the side of this bit (bone, a loop of gut...)
							float from, to;
							int tint;
							if (skin) {
								from = top;
								to = 0;
								tint = 0xFF8A2A2A;
							} else {
								from = face.top[nj * face.nu + ni];
								to = top;
								tint = 0xFFB4B4B4;
								if (from >= to) continue;
							}
							float[] wall = new float[3];
							wall[way[0] != 0 ? ua : va] = skin ? -(way[0] + way[1]) : way[0] + way[1];
							for (int corner = 0; corner < 4; corner++) {
								boolean far = corner == 1 || corner == 2;
								float[] p = new float[3];
								p[ua] = way[0] != 0 ? (way[0] > 0 ? a1 : a0) : far ? a1 : a0;
								p[va] = way[1] != 0 ? (way[1] > 0 ? b1 : b0) : far ? b1 : b0;
								p[axis] = level + side * (corner >= 2 ? to : from);
								buffer.addVertex(last, p[0] / 16F, p[1] / 16F, p[2] / 16F).setColor(tint).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
										.setLight(light).setNormal(last, wall[0], wall[1], wall[2]);
							}
						}
					}
				}
			});
		}
	}

	// the intestines: a rope out of an opened belly that hangs DOWN whichever way up the body is lying.
	// "down" has to be turned into this parts own directions first
	private static void rope(PoseStack poseStack, SubmitNodeCollector collector, Mark mark, int light) {
		float[] middle = {mark.x(), mark.y(), mark.z()};
		middle[mark.axis()] -= mark.side() * 0.8F;      // it starts down inside the hole
		Vector3f down = new Matrix4f(poseStack.last().pose()).invert().transformDirection(new Vector3f(0, -1, 0));
		if (down.lengthSquared() < 1.0E-9F) return;
		down.normalize();
		Vector3f out = new Vector3f();
		out.setComponent(mark.axis(), mark.side());
		Vector3f across = new Vector3f(out).cross(down);
		// {how far out of the wound, how far down, how far to the side} for every bend of the rope
		float[][] bends = {{0F, 0.5F, 0}, {2.4F, 1.5F, 0.6F}, {3.0F, 4.5F, -0.8F}, {2.2F, 7.5F, 0.9F}, {2.8F, 10F, -0.3F}, {2.0F, 12F, 0.4F}};
		float[] before = null;
		for (float[] bend : bends) {
			float[] p = {middle[0] + out.x * bend[0] + down.x * bend[1] + across.x * bend[2], middle[1] + out.y * bend[0] + down.y * bend[1] + across.y * bend[2],
					middle[2] + out.z * bend[0] + down.z * bend[1] + across.z * bend[2]};
			if (before != null) strip(poseStack, collector, before, p, light);
			before = p;
		}
	}

	// 1 flat square picture on a face of a part
	private static void quad(ModelPart part, PoseStack poseStack, SubmitNodeCollector collector, Identifier texture, int axis, int side,
			float x, float y, float z, float half, int light, float lift) {
		poseStack.pushPose();
		part.translateAndRotate(poseStack);
		float[] middle = {x, y, z};
		// a bit off the surface so it doesnt flicker with the skin (heads have a hat layer half a pixel out)
		middle[axis] += side * lift;
		int b = (axis + 1) % 3, c = (axis + 2) % 3;
		float[] normal = new float[3];
		normal[axis] = side;
		collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(texture), (last, buffer) -> {
			for (int corner = 0; corner < 4; corner++) {
				float u = corner == 1 || corner == 2 ? 1 : 0, v = corner >= 2 ? 1 : 0;
				float[] p = middle.clone();
				p[b] += (u * 2 - 1) * half;
				p[c] += (v * 2 - 1) * half;
				buffer.addVertex(last, p[0] / 16F, p[1] / 16F, p[2] / 16F)
						.setColor(-1)
						.setUv(u, v)
						.setOverlay(OverlayTexture.NO_OVERLAY)
						.setLight(light)
						.setNormal(last, normal[0], normal[1], normal[2]);
			}
		});
		poseStack.popPose();
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
