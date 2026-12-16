package com.justys.mygirlfriendsmod.client;

import com.justys.mygirlfriendsmod.gun.GunParticles;
import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteSet;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

// blood. the server only says "something got hit HERE, the blood sprays THAT way, this hard"
// (1 Burst particle) and everything u see gets made here on the client from that:
//   Burst   the wet pop at the wound and a jet shooting off it. it sticks to the mob that got hit
//           and throws out all the rest. a ball or a headshot also pumps out a few more spurts after
//   Mist    fine spray round the pop, tiny hard dots
//   Drop    drops flying off. shaded like little wet balls, and they stretch into streaks when fast
//   Spurt   a thick rope of blood: a few drops joined by strings that stretch, thin out and snap
//   Crown   the split second splash where a big drop lands
//   Gib     a chunk of meat, brain or bone that got knocked off a body. it bounces and lies there
//   Stain   what a drop leaves where it lands, flat on the block. what kind depends on how it lands,
//           same idea as the roblox blood system i like (BasedBlood), code and pictures are my own:
//             splash  it came in at a low angle so it skids into streaks the way it was going
//             puddle  it landed on the floor. more blood landing on a puddle makes it grow into a pool
//             drip    it hit a wall straight on: a big burst with runs dripping down
//           the stains stay for 10 seconds then fade
// a square particle is always flat, so the "volume" is in the pictures (tools/vfx/make_blood.py
// shades them like balls of liquid) and in building 1 thing out of a few squares
public final class BloodParticle {
	private BloodParticle() {}

	public static void register() {
		ParticleProviderRegistry registry = ParticleProviderRegistry.getInstance();
		registry.register(GunParticles.BLOOD_BURST, sprites ->
				(options, level, x, y, z, xSpeed, ySpeed, zSpeed, random) -> new Burst(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites));
		registry.register(GunParticles.BLOOD_MIST, sprites ->
				(options, level, x, y, z, xSpeed, ySpeed, zSpeed, random) -> new Mist(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites));
		registry.register(GunParticles.BLOOD_DROP, sprites ->
				(options, level, x, y, z, xSpeed, ySpeed, zSpeed, random) -> new Drop(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites));
		registry.register(GunParticles.BLOOD_SPURT, sprites ->
				(options, level, x, y, z, xSpeed, ySpeed, zSpeed, random) -> new Spurt(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites));
		registry.register(GunParticles.BLOOD_CROWN, sprites ->
				(options, level, x, y, z, xSpeed, ySpeed, zSpeed, random) -> new Crown(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites));
		registry.register(GunParticles.BLOOD_GIB, sprites ->
				(options, level, x, y, z, xSpeed, ySpeed, zSpeed, random) -> new Gib(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites));
		registry.register(GunParticles.BLOOD_PUDDLE, BloodParticle::stain);
		registry.register(GunParticles.BLOOD_DRIP, BloodParticle::stain);
		registry.register(GunParticles.BLOOD_SPLASH, BloodParticle::stain);
	}

	private static ParticleProvider<SimpleParticleType> stain(FabricSpriteSet sprites) {
		return (options, level, x, y, z, xSpeed, ySpeed, zSpeed, random) -> new Stain(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites);
	}

	// where each kind of picture starts in particles/blood_drop.json (make_blood.py writes them in this order)
	private static final int BEAD = 0, GLOB = 3, TEAR = 5, BRIDGE = 10, DROP_PICTURES = 14;
	private static final float[] TEAR_LONG = {2, 3, 4, 6, 8};      // how many times longer than wide each tear picture is
	private static final float[] BRIDGE_LONG = {2, 4, 8, 16};
	private static final float[] SQUARE = {1};

	// ---- so a huge fight cant flood the game: every bit of flying blood costs 1 from this, and it
	// fills back up over time. when its empty the least important bits just dont get made ----
	private static final float MOST = 400F, REFILL = 12F;
	private static float tokens = MOST;
	private static long tokenTime;
	private static ClientLevel tokenLevel;

	// left the world: let go of it and everything in it
	public static void forget() {
		tokenLevel = null;
		tokens = MOST;
		Stain.POOLS.clear();
		Stain.ALL.clear();
	}

	private static boolean take(ClientLevel level) {
		long now = level.getGameTime();
		if (level != tokenLevel || now < tokenTime) {
			// a different world: start fresh and forget the stains from the old one
			tokenLevel = level;
			tokens = MOST;
			Stain.POOLS.clear();
			Stain.ALL.clear();
		} else {
			tokens = Math.min(MOST, tokens + REFILL * (now - tokenTime));
		}
		tokenTime = now;
		if (tokens < 1F) return false;
		tokens--;
		return true;
	}

	// the kinds of drop. a particle cant be handed extra info when its made, so whoever makes one
	// leaves a note here right before (same trick as Stain.nextAlong) and the drop reads it
	private static final int SPRAY = 0, HEAVY = 1, MICRO = 2;
	private static int nextKind;
	private static float nextRadius, nextScale;
	private static int nextNodes;

	private static void drop(ClientLevel level, int kind, float radius, double x, double y, double z, Vec3 v) {
		if (!take(level)) return;
		nextKind = kind;
		nextRadius = radius;
		level.addParticle(GunParticles.BLOOD_DROP, x, y, z, v.x, v.y, v.z);
		nextKind = SPRAY;
		nextRadius = 0;
	}

	private static void spurt(ClientLevel level, int nodes, float radius, double x, double y, double z, Vec3 v) {
		if (!take(level)) return;
		nextNodes = nodes;
		nextRadius = radius;
		level.addParticle(GunParticles.BLOOD_SPURT, x, y, z, v.x, v.y, v.z);
		nextNodes = 0;
		nextRadius = 0;
	}

	// a direction with some random wobble and a bit of up in it, 1 long
	private static Vec3 wobble(RandomSource random, Vec3 d, double keep, double spread, double up) {
		return new Vec3(d.x * keep + random.nextGaussian() * spread, d.y * keep + random.nextGaussian() * spread + up,
				d.z * keep + random.nextGaussian() * spread).normalize();
	}

	// under this many degrees between the drop and the surface its a skid (splash) not a splat
	private static final double SPLASH_ANGLE = 42;

	// is there really a surface here for a stain to go on: something solid right behind the spot and
	// open air right in front of it. blood that started out INSIDE a block (off a body lying on the
	// floor, the wound can be a hair under the ground) used to "land" on the inside of the block and
	// leave a stain standing up out of the ground, all black cause its dark in there. not any more
	private static boolean surface(ClientLevel level, double x, double y, double z, double nx, double ny, double nz) {
		return solid(level, x - nx * 0.06, y - ny * 0.06, z - nz * 0.06) && !solid(level, x + nx * 0.06, y + ny * 0.06, z + nz * 0.06);
	}

	private static boolean solid(ClientLevel level, double x, double y, double z) {
		BlockPos pos = BlockPos.containing(x, y, z);
		VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
		if (shape.isEmpty()) return false;
		for (AABB box : shape.toAabbs()) {
			if (box.move(pos).contains(x, y, z)) return true;
		}
		return false;
	}

	// blood landed. x y z is the BOTTOM middle of the little 0.1 box it flies as, right after it
	// stopped. (xa ya za) is the way it was moving, (nx ny nz) the way the surface it hit faces.
	// scale makes the stain smaller for small drops, grow is how much a puddle under it grows
	private static void splat(ClientLevel level, RandomSource random, double x, double y, double z, double xa, double ya, double za,
			double nx, double ny, double nz, float scale, float grow) {
		// the stain sits a hair off the surface (a different hair each so 2 on top of each other dont flicker)
		double hair = 0.004 + random.nextDouble() * 0.01;
		double sx = x - nx * 0.05, sy = ny > 0 ? y : ny < 0 ? y + 0.1 : y + 0.05, sz = z - nz * 0.05;
		if (!surface(level, sx, sy, sz, nx, ny, nz)) return;
		boolean wall = ny == 0;
		// how steep it came in: 90 = straight at the surface, 0 = sliding along it
		double speed = Math.sqrt(xa * xa + ya * ya + za * za);
		if (speed < 1.0E-6) return;
		double into = Math.abs(xa * nx + ya * ny + za * nz) / speed;
		double angle = Math.toDegrees(Math.asin(Math.min(1.0, into)));
		SimpleParticleType kind;
		double size;   // blocks across, it rides in the length of the direction
		if (angle <= SPLASH_ANGLE) {
			// a low angle: it skids. tell the stain which way along the surface it was going
			double dot = (xa * nx + ya * ny + za * nz) / speed;
			Stain.nextAlong = new Vector3f((float) (xa / speed - nx * dot), (float) (ya / speed - ny * dot), (float) (za / speed - nz * dot)).normalize();
			kind = GunParticles.BLOOD_SPLASH;
			size = (wall ? 1.3 : 1.0) + random.nextDouble() * 0.9;
		} else if (wall) {
			kind = GunParticles.BLOOD_DRIP;
			size = 1.5 + random.nextDouble() * 1.3;
		} else {
			// floor (or ceiling): if theres a puddle right here already it just gets bigger
			if (ny > 0 && Stain.growNear(sx, sy, sz, grow)) return;
			kind = GunParticles.BLOOD_PUDDLE;
			size = (ny < 0 ? 0.4 : 0.7) + random.nextDouble() * 0.6;
		}
		size *= scale;
		level.addParticle(kind, sx + nx * hair, sy + ny * hair, sz + nz * hair, nx * size, ny * size, nz * size);
		Stain.nextAlong = null;
	}

	// something big landed hard: a little crown splashes up and a couple tiny drops bounce off
	private static void secondary(ClientLevel level, RandomSource random, double x, double y, double z, double xa, double ya, double za,
			double nx, double ny, double nz, float size) {
		double sx = x - nx * 0.05, sy = ny > 0 ? y : ny < 0 ? y + 0.1 : y + 0.05, sz = z - nz * 0.05;
		if (!surface(level, sx, sy, sz, nx, ny, nz)) return;
		float f = Math.max(0.6F, Math.min(1.4F, size));
		if (take(level)) level.addParticle(GunParticles.BLOOD_CROWN, sx + nx * 0.02, sy + ny * 0.02, sz + nz * 0.02, nx * f, ny * f, nz * f);
		double dot = xa * nx + ya * ny + za * nz;
		for (int i = 0; i < 2; i++) {
			double out = 0.07 + random.nextDouble() * 0.08;
			// bounced: the way it came in flipped off the surface, way slower, plus a kick straight out
			Vec3 v = new Vec3((xa - 2 * dot * nx) * 0.3 + nx * out + random.nextGaussian() * 0.04,
					(ya - 2 * dot * ny) * 0.3 + ny * out + random.nextGaussian() * 0.04,
					(za - 2 * dot * nz) * 0.3 + nz * out + random.nextGaussian() * 0.04);
			drop(level, MICRO, 0.016F + random.nextFloat() * 0.012F, sx + nx * 0.06, sy + ny * 0.06 - 0.05, sz + nz * 0.06, v);
		}
	}

	// which way the surface faces that stopped a move (0 0 0 = nothing stopped it)
	private static void normal(double[] n, double xa, double ya, double za, Vec3 can) {
		n[0] = can.x != xa ? -Math.signum(xa) : 0;
		n[1] = can.y != ya ? -Math.signum(ya) : 0;
		n[2] = can.z != za ? -Math.signum(za) : 0;
		if (n[1] != 0) n[0] = n[2] = 0;        // floor or ceiling wins if it hit a corner
		else if (n[0] != 0) n[2] = 0;
	}

	// ------------------------------------------------------------------------------------------
	// what all the flying blood shares: drawing squares wherever and whichever way it wants
	// ------------------------------------------------------------------------------------------
	private abstract static class Blood extends SingleQuadParticle {
		protected final List<TextureAtlasSprite> frames;
		protected float drawSize;      // HALF the width of the square about to be drawn, blocks

		protected Blood(ClientLevel level, double x, double y, double z, FabricSpriteSet sprites) {
			super(level, x, y, z, 0.0, 0.0, 0.0, sprites.get(level.getRandom()));
			this.frames = sprites.getSprites();
			this.xd = this.yd = this.zd = 0;   // the game gives every particle a random push, take it off
			this.drawSize = 0.05F;
		}

		@Override
		public float getQuadSize(float partialTick) {
			return this.drawSize;
		}

		@Override
		public Layer getLayer() {
			return Layer.TRANSLUCENT;
		}

		protected void picture(int index) {
			this.sprite = this.frames.get(Math.max(0, Math.min(this.frames.size() - 1, index)));
		}

		// 1 square at a spot in the world, turned the way rotation says. nothing gets drawn right in ur eye
		protected void quad(QuadParticleRenderState state, Camera camera, Quaternionf rotation, double wx, double wy, double wz, float partialTick) {
			Vec3 c = camera.position();
			float x = (float) (wx - c.x), y = (float) (wy - c.y), z = (float) (wz - c.z);
			if (x * x + y * y + z * z < 0.09F) return;
			this.extractRotatedQuad(state, rotation, x, y, z, partialTick);
		}

		// a STRETCHED thing going from a (its front, the top of the picture) to b (its tail).
		// a square cant be stretched, so the stretch is in the picture: this lays the square along
		// a -> b, turns it round that line to face the camera, and picks the picture thats closest
		// to "want" times longer than wide (longs[i] is how long picture first + i is).
		// gives false and draws nothing if its too short or ur looking straight down it, then the
		// caller draws a round one instead (a streak seen end on IS a ball)
		protected boolean axial(QuadParticleRenderState state, Camera camera, float partialTick, int first, float[] longs,
				double ax, double ay, double az, double bx, double by, double bz, float want) {
			Vec3 c = camera.position();
			float yx = (float) (ax - bx), yy = (float) (ay - by), yz = (float) (az - bz);
			float len = (float) Math.sqrt(yx * yx + yy * yy + yz * yz);
			if (len < 0.02F) return false;
			yx /= len;
			yy /= len;
			yz /= len;
			float mx = (float) ((ax + bx) * 0.5 - c.x), my = (float) ((ay + by) * 0.5 - c.y), mz = (float) ((az + bz) * 0.5 - c.z);
			// the bit of "toward the camera" thats square to the line
			float along = -(mx * yx + my * yy + mz * yz);
			float zx = -mx - yx * along, zy = -my - yy * along, zz = -mz - yz * along;
			float z2 = zx * zx + zy * zy + zz * zz, m2 = mx * mx + my * my + mz * mz;
			if (m2 < 0.09F || z2 <= 0.06F * m2) return false;
			float zl = (float) Math.sqrt(z2);
			Vector3f up = new Vector3f(yx, yy, yz), out = new Vector3f(zx / zl, zy / zl, zz / zl);
			// the front of the square has to face the camera or the game doesnt draw it
			Quaternionf rotation = new Quaternionf().setFromNormalized(new Matrix3f(new Vector3f(up).cross(out), up, out));
			int best = 0;
			for (int i = 1; i < longs.length; i++) {
				if (Math.abs(longs[i] - want) < Math.abs(longs[best] - want)) best = i;
			}
			this.picture(first + best);
			this.drawSize = len * 0.5F;
			this.extractRotatedQuad(state, rotation, mx, my, mz, partialTick);
			return true;
		}

		// a round ball of blood facing the camera
		protected void bead(QuadParticleRenderState state, Camera camera, float partialTick, int index, float radius, double wx, double wy, double wz) {
			this.picture(index);
			this.drawSize = radius * 1.2F;
			this.quad(state, camera, new Quaternionf(camera.rotation()), wx, wy, wz, partialTick);
		}
	}

	// ------------------------------------------------------------------------------------------
	// the pop at the wound. the only blood the server sends: the direction is the way the blood
	// sprays OUT of the body there and its length is what kind of hit it was (gun/GunShooting)
	// ------------------------------------------------------------------------------------------
	private static class Burst extends Blood {
		// per kind of hit:        -  light  pellet  ball in  exit  head in  head exit
		private static final float[] BIG    = {0, 0.70F, 0.90F, 1.10F, 1.50F, 1.30F, 1.90F};
		private static final int[] SHOWN    = {0, 6, 7, 7, 7, 8, 8};          // ticks the pop is drawn
		private static final int[] LIFE     = {0, 6, 7, 16, 7, 20, 8};        // longer = it keeps pumping
		private static final int[] MISTS    = {0, 1, 2, 3, 5, 4, 6};
		private static final int[] SPRAYS   = {0, 3, 7, 8, 16, 10, 22};
		private static final int[] HEAVIES  = {0, 0, 1, 1, 4, 1, 6};
		private static final int[] SPURTS   = {0, 0, 1, 2, 3, 2, 4};
		private static final int[] NODES    = {0, 0, 3, 3, 5, 3, 5};
		// the pumping after a ball / headshot went in: {tick, drops in the rope, speed}
		private static final float[][] PUMP_BALL = {{3, 4, 0.34F}, {9, 3, 0.24F}};
		private static final float[][] PUMP_HEAD = {{3, 4, 0.36F}, {9, 4, 0.26F}, {15, 3, 0.17F}};

		private final Vec3 out;            // the way it sprays
		private final int kind;
		private final float big;
		private final int shown;
		private final float[][] pump;
		private final Vec3 pumpWay;
		private Entity victim;             // who got hit, the pop sticks to them
		private Vec3 offset = Vec3.ZERO;

		private Burst(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, FabricSpriteSet sprites) {
			super(level, x, y, z, sprites);
			double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
			this.kind = Math.max(1, Math.min(6, (int) Math.round(len)));
			this.out = len < 1.0E-4 ? new Vec3(0, 1, 0) : new Vec3(dx / len, dy / len, dz / len);
			this.big = BIG[this.kind];
			this.shown = SHOWN[this.kind];
			this.lifetime = LIFE[this.kind];
			this.gravity = 0;
			this.hasPhysics = false;
			this.picture(0);
			this.pump = this.kind == 3 ? PUMP_BALL : this.kind == 5 ? PUMP_HEAD : null;
			this.pumpWay = wobble(this.random, this.out, 0.6, 0.15, 0.55);

			// stick to whoever is standing here
			Vec3 at = new Vec3(x, y, z);
			double nearest = Double.MAX_VALUE;
			for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(0.75))) {
				double far = entity.getBoundingBox().getCenter().distanceToSqr(at);
				if (far < nearest && entity.getBoundingBox().inflate(0.3).contains(at)) {
					nearest = far;
					this.victim = entity;
					this.offset = at.subtract(entity.position());
				}
			}

			// far away or particles turned down: way less
			ParticleStatus setting = Minecraft.getInstance().options.particles().get();
			double camera = Minecraft.getInstance().gameRenderer.mainCamera().position().distanceTo(at);
			int sprays = SPRAYS[this.kind], heavies = HEAVIES[this.kind], spurts = SPURTS[this.kind], mists = MISTS[this.kind];
			if (setting == ParticleStatus.MINIMAL || camera > 48) {
				sprays = Math.max(1, sprays / 3);
				heavies = spurts = mists = 0;
			} else if (setting == ParticleStatus.DECREASED) {
				sprays = Math.max(1, sprays / 2);
				heavies /= 2;
				spurts = (spurts + 1) / 2;
				mists /= 2;
			}
			if (camera < 1.5) mists = 0;    // not a face full of dots

			boolean exit = this.kind == 4 || this.kind == 6;
			// drops first then ropes then mist, so if theres too much blood about its the mist that goes
			for (int i = 0; i < sprays; i++) {
				Vec3 way = exit ? wobble(this.random, this.out, 1.0, 0.30, 0.15) : wobble(this.random, this.out, 0.7, 0.5, 0.25);
				double speed = exit ? 0.18 + this.random.nextDouble() * this.random.nextDouble() * 0.50 : 0.08 + this.random.nextDouble() * 0.22;
				double start = this.random.nextDouble() * 0.1;
				drop(level, SPRAY, 0, x + this.out.x * start, y + this.out.y * start - 0.05, z + this.out.z * start, way.scale(speed));
			}
			for (int i = 0; i < heavies; i++) {
				Vec3 way = wobble(this.random, this.out, 1.0, 0.22, 0.15);
				drop(level, HEAVY, 0.07F + this.random.nextFloat() * 0.04F, x, y - 0.05, z, way.scale(0.12 + this.random.nextDouble() * 0.18));
			}
			for (int i = 0; i < spurts; i++) {
				Vec3 way = exit ? wobble(this.random, this.out, 1.0, 0.30, 0.28) : wobble(this.random, this.out, 0.6, 0.45, 0.45);
				double speed = exit ? 0.35 + this.random.nextDouble() * 0.25 : 0.22 + this.random.nextDouble() * 0.16;
				spurt(level, NODES[this.kind], exit ? 0.08F : 0.06F, x, y - 0.05, z, way.scale(speed));
			}
			for (int i = 0; i < mists; i++) {
				if (!take(level)) break;
				Vec3 way = wobble(this.random, this.out, 1.0, 0.35, 0);
				double start = this.random.nextDouble() * 0.15, speed = 0.18 + this.random.nextDouble() * 0.27;
				nextScale = this.kind >= 3 ? 1.0F : 0.7F;
				level.addParticle(GunParticles.BLOOD_MIST, x + this.out.x * start + this.random.nextGaussian() * 0.05,
						y + this.out.y * start + this.random.nextGaussian() * 0.05, z + this.out.z * start + this.random.nextGaussian() * 0.05,
						way.x * speed, way.y * speed, way.z * speed);
				nextScale = 0;
			}
		}

		@Override
		public void tick() {
			if (this.victim != null && !this.victim.isRemoved()) {
				Vec3 at = this.victim.position().add(this.offset);
				this.setPos(at.x, at.y, at.z);
			}
			this.xo = this.x;
			this.yo = this.y;
			this.zo = this.z;
			if (this.age++ >= this.lifetime) {
				this.remove();
				return;
			}
			if (this.pump == null) return;
			// the heart is still going: a rope of blood pumps out the hole, weaker every time
			for (float[] beat : this.pump) {
				if (this.age == (int) beat[0]) {
					spurt(this.level, (int) beat[1], 0.07F, this.x, this.y - 0.05, this.z, this.pumpWay.scale(beat[2]));
				}
			}
		}

		@Override
		public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
			if (this.age >= this.shown || this.frames.size() < 14) return;
			double px = this.x, py = this.y, pz = this.z;
			if (this.victim != null && !this.victim.isRemoved()) {
				Vec3 at = this.victim.getPosition(partialTick).add(this.offset);
				px = at.x;
				py = at.y;
				pz = at.z;
			}
			float t = Math.min(1F, (this.age + partialTick) / this.shown);
			float ease = 1F - (1F - t) * (1F - t);
			// the ball: blobs bursting out all round. the breaking up is in the frames, it never goes see thru
			this.picture(Math.min(7, (int) (t * 8)));
			this.drawSize = this.big * (0.14F + 0.24F * ease);
			this.quad(state, camera, new Quaternionf(camera.rotation()), px + this.out.x * 0.06, py + this.out.y * 0.06, pz + this.out.z * 0.06, partialTick);
			// the jet: shoots off the wound the way the blood sprays (not drawn if ur looking straight down it)
			float half = this.big * (0.20F + 0.35F * ease);
			this.axial(state, camera, partialTick, 8 + Math.min(5, (int) (t * 6)), SQUARE,
					px + this.out.x * half * 1.9, py + this.out.y * half * 1.9, pz + this.out.z * half * 1.9,
					px - this.out.x * half * 0.1, py - this.out.y * half * 0.1, pz - this.out.z * half * 0.1, 1F);
		}
	}

	// ------------------------------------------------------------------------------------------
	// fine spray. shoots out fast, the air stops it almost right away, then it hangs and sinks
	// ------------------------------------------------------------------------------------------
	private static class Mist extends Blood {
		private final int cloud;
		private final float scale, spin;

		private Mist(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, FabricSpriteSet sprites) {
			super(level, x, y, z, sprites);
			this.scale = nextScale > 0 ? nextScale : 1F;
			nextScale = 0;
			this.xd = xSpeed;
			this.yd = ySpeed;
			this.zd = zSpeed;
			this.friction = 0.68F;
			this.gravity = 0;
			this.hasPhysics = true;        // it stops at walls
			this.setSize(0.1F, 0.1F);
			this.lifetime = 14 + this.random.nextInt(10);
			this.cloud = this.random.nextInt(2) * 6;
			this.roll = this.oRoll = this.random.nextFloat() * (float) (Math.PI * 2);
			this.spin = (this.random.nextFloat() - 0.5F) * 0.06F;
			this.alpha = 0.9F;
			float shade = 0.8F + this.random.nextFloat() * 0.2F;
			this.setColor(shade, shade, shade);
			this.picture(this.cloud);
			this.drawSize = this.scale * 0.16F;
		}

		@Override
		public void tick() {
			this.oRoll = this.roll;
			this.roll += this.spin;
			this.gravity = this.age < 4 ? 0F : 0.2F;
			super.tick();
			float done = Math.min(1F, this.age / (float) this.lifetime);
			// it thins out by losing dots (in the frames) not by fading
			this.picture(this.cloud + Math.min(5, (int) (done * 6)));
			this.drawSize = this.scale * (0.16F + 0.40F * (1F - (1F - done) * (1F - done)));
		}
	}

	// ------------------------------------------------------------------------------------------
	// a drop of blood flying thru the air
	// ------------------------------------------------------------------------------------------
	private static class Drop extends Blood {
		private final int kind, look;
		private final float radius;
		private float shrink = 1F;

		private Drop(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, FabricSpriteSet sprites) {
			super(level, x, y, z, sprites);
			this.kind = nextKind;
			this.radius = nextRadius > 0 ? nextRadius : 0.035F + 0.03F * (float) Math.pow(this.random.nextFloat(), 1.5);
			nextKind = SPRAY;
			nextRadius = 0;
			this.xd = xSpeed;
			this.yd = ySpeed;
			this.zd = zSpeed;
			this.gravity = 1.0F;
			// the air slows small drops down way more than big ones
			this.friction = 0.93F + 0.055F * Math.max(0F, Math.min(1F, (this.radius - 0.035F) / 0.06F));
			this.hasPhysics = false;   // landing is done by hand in move() so it can leave a stain
			this.lifetime = this.kind == MICRO ? Math.max(5, Math.min(10, (int) Math.ceil(2 * Math.max(ySpeed, 0) / 0.04) + 2)) : 60;
			this.look = this.random.nextInt(3);
			this.setSize(0.1F, 0.1F);
			this.picture(BEAD + this.look);
		}

		@Override
		public void tick() {
			super.tick();
			if (this.removed) return;
			// blood doesnt fly thru water
			if (!this.level.getFluidState(BlockPos.containing(this.x, this.y + 0.05, this.z)).isEmpty()) {
				this.remove();
				return;
			}
			// right at the end it shrinks away instead of fading (fading would pop)
			this.shrink = Math.min(1F, (this.lifetime - this.age) / 6F);
		}

		@Override
		public void move(double xa, double ya, double za) {
			if (xa == 0 && ya == 0 && za == 0) return;
			if (this.kind == MICRO) {
				// the tiny bounced drops dont land on anything, they just fly a moment and go
				super.move(xa, ya, za);
				return;
			}
			Vec3 can = Entity.collideBoundingBox(CollisionContext.positionContext(this.y), new Vec3(xa, ya, za), this.getBoundingBox(), this.level, List.of());
			if (can.x != 0 || can.y != 0 || can.z != 0) {
				this.setBoundingBox(this.getBoundingBox().move(can));
				this.setLocationFromBoundingbox();
			}
			double[] n = new double[3];
			normal(n, xa, ya, za, can);
			if (n[0] == 0 && n[1] == 0 && n[2] == 0) return;
			if (this.kind == HEAVY) {
				splat(this.level, this.random, this.x, this.y, this.z, xa, ya, za, n[0], n[1], n[2], 1.0F, 1.2F);
				if (xa * xa + ya * ya + za * za > 0.04) {
					secondary(this.level, this.random, this.x, this.y, this.z, xa, ya, za, n[0], n[1], n[2], this.radius / 0.05F);
				}
			} else if (this.random.nextFloat() < 0.6F) {
				// small drops leave small stains, and not every one leaves one
				splat(this.level, this.random, this.x, this.y, this.z, xa, ya, za, n[0], n[1], n[2],
						Math.max(0.35F, Math.min(0.8F, this.radius / 0.05F)), 1.08F);
			} else if (n[1] > 0) {
				Stain.growNear(this.x, this.y, this.z, 1.08F);
			}
			this.remove();
		}

		@Override
		public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
			double hx = this.xo + (this.x - this.xo) * partialTick, hy = this.yo + (this.y - this.yo) * partialTick + 0.05, hz = this.zo + (this.z - this.zo) * partialTick;
			float r = this.radius * this.shrink;
			if (r <= 0.001F) return;
			if (this.frames.size() < DROP_PICTURES) {
				this.bead(state, camera, partialTick, 0, r, hx, hy, hz);
				return;
			}
			double speed = Math.sqrt(this.xd * this.xd + this.yd * this.yd + this.zd * this.zd);
			float wide = 2 * r;
			// the faster its going the longer it smears (ur eye cant keep up), up to 8 times its width
			float length = (float) Math.max(wide, Math.min(8 * wide, speed * 1.4));
			if (this.kind != MICRO && speed >= 0.02 && length >= wide * 1.5F) {
				double dx = this.xd / speed, dy = this.yd / speed, dz = this.zd / speed;
				double fx = hx + dx * r, fy = hy + dy * r, fz = hz + dz * r;
				if (this.axial(state, camera, partialTick, TEAR, TEAR_LONG, fx, fy, fz, fx - dx * length, fy - dy * length, fz - dz * length, length / wide)) {
					return;
				}
			}
			// slow, or seen end on: a round ball. the big ones wobble between 2 lumpy pictures
			int index = this.kind == HEAVY ? GLOB + ((this.age / 2 + this.look) & 1) : BEAD + this.look;
			this.bead(state, camera, partialTick, index, r, hx, hy, hz);
		}
	}

	// ------------------------------------------------------------------------------------------
	// a rope of blood: a few drops that leave together, the front ones a bit faster, joined by
	// strings. as they pull apart the strings get thinner and then snap, back end first
	// ------------------------------------------------------------------------------------------
	private static class Spurt extends Blood {
		private final int count;
		private final double[] px, py, pz, ox, oy, oz, vx, vy, vz;
		private final float[] radius;
		private final boolean[] dead;
		private boolean landed;

		private Spurt(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, FabricSpriteSet sprites) {
			super(level, x, y, z, sprites);
			this.count = Math.max(2, Math.min(6, nextNodes > 0 ? nextNodes : 3));
			float size = nextRadius > 0 ? nextRadius : 0.06F;
			nextNodes = 0;
			nextRadius = 0;
			this.px = new double[this.count];
			this.py = new double[this.count];
			this.pz = new double[this.count];
			this.ox = new double[this.count];
			this.oy = new double[this.count];
			this.oz = new double[this.count];
			this.vx = new double[this.count];
			this.vy = new double[this.count];
			this.vz = new double[this.count];
			this.radius = new float[this.count];
			this.dead = new boolean[this.count];
			for (int i = 0; i < this.count; i++) {
				this.px[i] = this.ox[i] = x;
				this.py[i] = this.oy[i] = y;
				this.pz[i] = this.oz[i] = z;
				double slower = 1 - 0.05 * i;
				this.vx[i] = xSpeed * slower + (this.random.nextDouble() - 0.5) * 0.016;
				this.vy[i] = ySpeed * slower + (this.random.nextDouble() - 0.5) * 0.016;
				this.vz[i] = zSpeed * slower + (this.random.nextDouble() - 0.5) * 0.016;
				this.radius[i] = size * (1 - 0.13F * i);
			}
			this.gravity = 0;
			this.hasPhysics = false;
			this.lifetime = 70;
			this.picture(BEAD);
		}

		@Override
		public void tick() {
			this.xo = this.x;
			this.yo = this.y;
			this.zo = this.z;
			if (this.age++ >= this.lifetime) {
				this.remove();
				return;
			}
			double[] n = new double[3];
			double cx = 0, cy = 0, cz = 0;
			int alive = 0;
			for (int i = 0; i < this.count; i++) {
				if (this.dead[i]) continue;
				this.ox[i] = this.px[i];
				this.oy[i] = this.py[i];
				this.oz[i] = this.pz[i];
				this.vy[i] -= 0.04;
				double xa = this.vx[i], ya = this.vy[i], za = this.vz[i];
				// every drop of the rope is its own little 0.1 box, same as a Drop
				AABB box = new AABB(this.px[i] - 0.05, this.py[i], this.pz[i] - 0.05, this.px[i] + 0.05, this.py[i] + 0.1, this.pz[i] + 0.05);
				Vec3 can = Entity.collideBoundingBox(CollisionContext.positionContext(this.py[i]), new Vec3(xa, ya, za), box, this.level, List.of());
				this.px[i] += can.x;
				this.py[i] += can.y;
				this.pz[i] += can.z;
				normal(n, xa, ya, za, can);
				if (n[0] != 0 || n[1] != 0 || n[2] != 0) {
					this.land(i, xa, ya, za, n);
					this.dead[i] = true;
					continue;
				}
				if (!this.level.getFluidState(BlockPos.containing(this.px[i], this.py[i] + 0.05, this.pz[i])).isEmpty()) {
					this.dead[i] = true;
					continue;
				}
				this.vx[i] *= 0.98;
				this.vy[i] *= 0.98;
				this.vz[i] *= 0.98;
				cx += this.px[i];
				cy += this.py[i];
				cz += this.pz[i];
				alive++;
			}
			if (alive == 0) {
				this.remove();
				return;
			}
			// the game decides if a particle is on screen from this 1 spot, so keep it in the middle of the rope
			this.setPos(cx / alive, cy / alive, cz / alive);
		}

		private void land(int i, double xa, double ya, double za, double[] n) {
			if (!this.landed) {
				// the first of the rope to land hits hard: a full stain and a splash
				this.landed = true;
				splat(this.level, this.random, this.px[i], this.py[i], this.pz[i], xa, ya, za, n[0], n[1], n[2], 1.0F, 1.2F);
				secondary(this.level, this.random, this.px[i], this.py[i], this.pz[i], xa, ya, za, n[0], n[1], n[2], 1.0F);
			} else if (n[1] > 0 && Stain.growNear(this.px[i], this.py[i], this.pz[i], 1.2F)) {
				// the rest pile onto the puddle
			} else if (this.random.nextBoolean()) {
				splat(this.level, this.random, this.px[i], this.py[i], this.pz[i], xa, ya, za, n[0], n[1], n[2], 0.5F, 1.2F);
			}
		}

		@Override
		public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
			boolean plain = this.frames.size() < DROP_PICTURES;
			double lx = 0, ly = 0, lz = 0;
			boolean last = false;
			for (int i = 0; i < this.count; i++) {
				if (this.dead[i]) {
					last = false;
					continue;
				}
				double x = this.ox[i] + (this.px[i] - this.ox[i]) * partialTick, y = this.oy[i] + (this.py[i] - this.oy[i]) * partialTick + 0.05,
						z = this.oz[i] + (this.pz[i] - this.oz[i]) * partialTick;
				this.bead(state, camera, partialTick, plain ? 0 : BEAD + i % 3, this.radius[i], x, y, z);
				if (last && !plain) {
					// the string to the drop in front. the further apart they are the thinner it is,
					// and past about 3 drops apart its snapped and theres nothing
					double apart = Math.sqrt((x - lx) * (x - lx) + (y - ly) * (y - ly) + (z - lz) * (z - lz));
					float thin = (float) Math.pow(apart / (this.radius[i] + this.radius[i - 1]), 2.5);
					if (thin >= 1.5F && thin <= 20F) {
						this.axial(state, camera, partialTick, BRIDGE, BRIDGE_LONG, lx, ly, lz, x, y, z, thin);
					}
				}
				lx = x;
				ly = y;
				lz = z;
				last = true;
			}
		}
	}

	// ------------------------------------------------------------------------------------------
	// the splash where something big landed: a ring racing out flat on the surface, and on floors
	// a little crown standing up out of it. gone in a quarter second
	// ------------------------------------------------------------------------------------------
	private static class Crown extends Blood {
		private final Quaternionf flat;
		private final boolean floor;
		private final float big;

		private Crown(ClientLevel level, double x, double y, double z, double nx, double ny, double nz, FabricSpriteSet sprites) {
			super(level, x, y, z, sprites);
			double size = Math.sqrt(nx * nx + ny * ny + nz * nz);
			if (size < 1.0E-4) { size = 1; ny = 1; }
			this.big = (float) size;
			this.floor = ny / size > 0.5;
			this.flat = new Quaternionf().rotationTo(0, 0, 1, (float) (nx / size), (float) (ny / size), (float) (nz / size))
					.rotateZ(this.random.nextFloat() * (float) (Math.PI * 2));
			this.gravity = 0;
			this.hasPhysics = false;
			this.lifetime = 5;
			this.picture(0);
		}

		@Override
		public void tick() {
			this.xo = this.x;
			this.yo = this.y;
			this.zo = this.z;
			if (this.age++ >= this.lifetime) this.remove();
		}

		@Override
		public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
			if (this.frames.size() < 10) return;
			float t = Math.min(1F, (this.age + partialTick) / 5F);
			int frame = Math.min(4, this.age);
			this.picture(frame);
			this.drawSize = this.big * (0.06F + 0.14F * t);
			this.quad(state, camera, this.flat, this.x, this.y, this.z, partialTick);
			if (!this.floor) return;
			// the crown standing up, turned to face u (it only turns left and right so it stays upright)
			Vec3 c = camera.position();
			float half = this.big * (0.09F + 0.07F * t);
			this.picture(5 + frame);
			this.drawSize = half;
			this.quad(state, camera, new Quaternionf().rotationY((float) Math.atan2(c.x - this.x, c.z - this.z)), this.x, this.y + half, this.z, partialTick);
		}
	}

	// ------------------------------------------------------------------------------------------
	// chunks knocked off a body. where each kind starts in particles/blood_gib.json and how many there are
	// ------------------------------------------------------------------------------------------
	public static final int GIB_MEAT = 0, GIB_BRAIN = 1, GIB_BONE = 2, GIB_GUT = 3, GIB_ORGAN = 4;
	private static final int[] GIB_FIRST = {0, 3, 5, 7, 10}, GIB_COUNT = {3, 2, 2, 3, 2};
	private static int nextGib;

	// throw some chunks from a spot, roughly the way "way" points
	public static void gibs(ClientLevel level, int kind, int count, double x, double y, double z, Vec3 way, double speed) {
		RandomSource random = level.getRandom();
		Vec3 d = way.lengthSqr() < 1.0E-6 ? new Vec3(0, 1, 0) : way.normalize();
		for (int i = 0; i < count; i++) {
			if (!take(level)) return;
			Vec3 v = wobble(random, d, 1.0, 0.45, 0.35).scale(speed * (0.5 + random.nextDouble() * 0.7));
			nextGib = kind + 1;
			level.addParticle(GunParticles.BLOOD_GIB, x, y, z, v.x, v.y, v.z);
			nextGib = 0;
		}
	}

	private static class Gib extends Blood {
		private final int kind;
		private final float radius;
		private float spin;
		private boolean resting, marked;

		private Gib(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, FabricSpriteSet sprites) {
			super(level, x, y, z, sprites);
			this.kind = Math.max(0, Math.min(4, nextGib - 1));
			nextGib = 0;
			this.xd = xSpeed;
			this.yd = ySpeed;
			this.zd = zSpeed;
			this.gravity = 1.0F;
			this.friction = 0.98F;
			this.hasPhysics = false;       // bouncing is done by hand in move()
			this.lifetime = 200;           // lies there 10 seconds like the stains
			// loops of gut and organs are the big bits
			this.radius = (this.kind == GIB_GUT ? 0.13F : this.kind == GIB_ORGAN ? 0.1F : this.kind == GIB_MEAT ? 0.07F : 0.055F) + this.random.nextFloat() * 0.04F;
			this.roll = this.oRoll = this.random.nextFloat() * (float) (Math.PI * 2);
			this.spin = (this.random.nextFloat() - 0.5F) * 0.9F;
			this.setSize(0.1F, 0.1F);
			this.picture(GIB_FIRST[this.kind] + this.random.nextInt(GIB_COUNT[this.kind]));
			this.drawSize = this.radius;
		}

		@Override
		public void tick() {
			this.oRoll = this.roll;
			if (!this.resting) this.roll += this.spin;
			super.tick();
			this.drawSize = this.radius * Math.min(1F, (this.lifetime - this.age) / 10F);
		}

		@Override
		public void move(double xa, double ya, double za) {
			if (this.resting || (xa == 0 && ya == 0 && za == 0)) return;
			Vec3 can = Entity.collideBoundingBox(CollisionContext.positionContext(this.y), new Vec3(xa, ya, za), this.getBoundingBox(), this.level, List.of());
			if (can.x != 0 || can.y != 0 || can.z != 0) {
				this.setBoundingBox(this.getBoundingBox().move(can));
				this.setLocationFromBoundingbox();
			}
			double[] n = new double[3];
			normal(n, xa, ya, za, can);
			if (n[0] == 0 && n[1] == 0 && n[2] == 0) return;
			// the first thing it hits gets a bloody mark (not bone, bones dry)
			if (!this.marked && this.kind != GIB_BONE) {
				splat(this.level, this.random, this.x, this.y, this.z, xa, ya, za, n[0], n[1], n[2], 0.45F, 1.1F);
			}
			this.marked = true;
			// it bounces: the speed into the surface flips and most of it is lost, the rest drags
			double into = this.xd * n[0] + this.yd * n[1] + this.zd * n[2];
			this.xd = (this.xd - 1.35 * into * n[0]) * 0.6;
			this.yd = (this.yd - 1.35 * into * n[1]) * 0.6;
			this.zd = (this.zd - 1.35 * into * n[2]) * 0.6;
			this.spin *= 0.5F;
			if (n[1] > 0 && this.xd * this.xd + this.yd * this.yd + this.zd * this.zd < 0.006) {
				// too slow to bounce again: it lies where it is
				this.resting = true;
				this.xd = this.yd = this.zd = 0;
				this.gravity = 0;
			}
		}
	}

	// ------------------------------------------------------------------------------------------
	// the stain a drop leaves. it doesnt move, it lies flat on the block
	// ------------------------------------------------------------------------------------------
	private static class Stain extends SingleQuadParticle {
		private static final int LIFE = 200;       // 10 seconds
		private static final int FADE = 40;        // fades out over the last 2 of them
		private static final int SPREAD = 30;      // ticks it takes to spread out to its full size
		private static final int MOST_STAINS = 300; // more than this and the oldest ones start fading early

		private static final float BIGGEST_POOL = 1.6F;   // a pool stops growing at this (half its width, blocks)
		// set by a drop right before it makes a splash stain: which way along the surface it was going
		static Vector3f nextAlong;
		// the puddles on floors that are around rn, so new blood landing on one can grow it
		private static final List<Stain> POOLS = new ArrayList<>();
		// every stain thats around rn, oldest first
		private static final ArrayDeque<Stain> ALL = new ArrayDeque<>();

		private final Quaternionf facing;
		private final BlockPos block;
		private float fullSize, fromSize;
		private int spreadAge;
		// the last game tick this stain was alive on. the game can throw particles away without
		// telling them (reloading textures does), so a stain that stopped ticking is gone
		private long seen;

		private boolean gone() {
			return this.removed || this.level.getGameTime() - this.seen > 5;
		}

		// more blood landed here: if theres a puddle under it that one grows (and lasts longer) and this gives true
		static boolean growNear(double x, double y, double z, float by) {
			POOLS.removeIf(Stain::gone);
			for (Stain pool : POOLS) {
				double reach = Math.max(0.3, pool.fullSize * 0.8);
				double dx = pool.x - x, dz = pool.z - z;
				if (Math.abs(pool.y - y) < 0.1 && dx * dx + dz * dz < reach * reach) {
					pool.fromSize = pool.quadSize;
					pool.fullSize = Math.min(BIGGEST_POOL, pool.fullSize * by);
					pool.spreadAge = 0;
					pool.lifetime = pool.age + LIFE;
					return true;
				}
			}
			return false;
		}

		@Override
		public void remove() {
			POOLS.remove(this);
			ALL.remove(this);
			super.remove();
		}

		private Stain(ClientLevel level, double x, double y, double z, double nx, double ny, double nz, FabricSpriteSet sprites) {
			super(level, x, y, z, 0.0, 0.0, 0.0, sprites.get(level.getRandom()));
			double size = Math.sqrt(nx * nx + ny * ny + nz * nz);
			if (size < 1.0E-4) { size = 0.4; ny = 1; }
			float fx = (float) (nx / size), fy = (float) (ny / size), fz = (float) (nz / size);
			this.xd = this.yd = this.zd = 0;
			this.gravity = 0;
			this.hasPhysics = false;
			this.lifetime = LIFE;
			this.fullSize = (float) size * 0.5F;
			this.fromSize = this.quadSize = this.fullSize * 0.5F;
			Vector3f along = nextAlong;
			nextAlong = null;
			if (along != null) {
				// a splash: lie flat with the top of the picture pointing the way the drop was going
				Vector3f out = new Vector3f(fx, fy, fz);
				this.facing = new Quaternionf().setFromNormalized(new Matrix3f(new Vector3f(along).cross(out), along, out));
			} else if (Math.abs(fy) < 0.5F) {
				// a wall: stand it upright so the drips run DOWN
				this.facing = new Quaternionf().rotationY((float) Math.atan2(fx, fz));
			} else {
				// floor or ceiling: turned a random way so 2 with the same picture dont look the same
				this.facing = new Quaternionf().rotationTo(0, 0, 1, fx, fy, fz).rotateZ(this.random.nextFloat() * (float) (Math.PI * 2));
			}
			this.block = BlockPos.containing(x - fx * 0.1, y - fy * 0.1, z - fz * 0.1);
			if (along == null && fy > 0.5F) POOLS.add(this);
			this.seen = level.getGameTime();
			ALL.addLast(this);
			// too many about: the oldest start fading now (and stop being puddles new blood can top up)
			if (ALL.size() > MOST_STAINS) ALL.removeIf(Stain::gone);
			while (ALL.size() > MOST_STAINS) {
				Stain old = ALL.pollFirst();
				old.lifetime = Math.min(old.lifetime, old.age + FADE);
				POOLS.remove(old);
			}
		}

		@Override
		public Layer getLayer() {
			return Layer.TRANSLUCENT;
		}

		@Override
		public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
			this.extractRotatedQuad(state, camera, this.facing, partialTick);
		}

		@Override
		public void tick() {
			this.xo = this.x;
			this.yo = this.y;
			this.zo = this.z;
			this.seen = this.level.getGameTime();
			if (this.age++ >= this.lifetime) {
				this.remove();
				return;
			}
			// the block got broken so the stain goes with it
			if (this.age % 5 == 0 && this.level.getBlockState(this.block).isAir()) {
				this.remove();
				return;
			}
			// it lands half size and spreads out, fast at first then slower (again every time a pool grows)
			float spread = Math.min(1F, this.spreadAge++ / (float) SPREAD);
			this.quadSize = this.fromSize + (this.fullSize - this.fromSize) * (1F - (1F - spread) * (1F - spread));
			this.alpha = Math.min(1F, (this.lifetime - this.age) / (float) FADE);
		}
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
