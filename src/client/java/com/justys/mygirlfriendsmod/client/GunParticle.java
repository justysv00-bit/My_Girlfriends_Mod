package com.justys.mygirlfriendsmod.client;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.shapes.CollisionContext;
import com.justys.mygirlfriendsmod.client.viewmodel.GunThirdPerson;
import com.justys.mygirlfriendsmod.gun.GunParticles;
import java.util.List;
import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteSet;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

// how the gun particles look and move. all 3 kinds (flash, smoke, wisp) are this same class with
// different numbers. the particle plays its flipbook frames in order over its life
public class GunParticle extends SingleQuadParticle {
	// life        how many ticks it lasts (it gets a bit of random on top)
	// startSize   how big it is when it spawns, in blocks
	// endSize     how big it is when it dies
	// alpha       how see through it is (1 = solid)
	// friction    how fast it slows down (1 = never)
	// rise        how fast it floats up
	// spin        how fast it can turn, each puff picks a random speed up to this
	// glow        true = always full bright like fire, false = lit by the world
	// stick       how many ticks it stays stuck on the gun that made it (0 = never, it just floats off)
	private record Look(int life, float startSize, float endSize, float alpha, float friction, float rise, float spin, boolean glow, int stick) {}

	private static final Look FLASH = new Look(5, 0.6F, 1.1F, 1.0F, 0.5F, 0F, 0F, true, 100);   // stuck its whole life
	private static final Look SMOKE = new Look(44, 0.8F, 3.4F, 0.95F, 0.8F, 0.003F, 0.02F, false, 0);
	private static final Look MUZZLE_SMOKE = new Look(28, 0.45F, 2.0F, 0.9F, 0.8F, 0.003F, 0.02F, false, 8);
	private static final Look WISP = new Look(90, 0.8F, 2.8F, 0.7F, 0.9F, 0.005F, 0.012F, false, 0);

	public static void register() {
		ParticleProviderRegistry registry = ParticleProviderRegistry.getInstance();
		registry.register(GunParticles.FLASH, sprites -> provider(sprites, FLASH));
		registry.register(GunParticles.SMOKE, sprites -> provider(sprites, SMOKE));
		registry.register(GunParticles.MUZZLE_SMOKE, sprites -> provider(sprites, MUZZLE_SMOKE));
		registry.register(GunParticles.WISP, sprites -> provider(sprites, WISP));
	}

	private static ParticleProvider<SimpleParticleType> provider(FabricSpriteSet sprites, Look look) {
		return (options, level, x, y, z, xSpeed, ySpeed, zSpeed, random) -> new GunParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites, look);
	}

	private final FabricSpriteSet sprites;
	private final Look look;
	private final float spin;
	private final float driftX, driftZ;
	// the flash (and the first puff of smoke for a moment) stays stuck on the gun that made it. holder is whoever shot and the 3 numbers are
	// where the flash is from their eyes (to the right, up, and forward the way theyre looking)
	private Player holder;
	private double holdRight, holdUp, holdForward;

	private GunParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, FabricSpriteSet sprites, Look look) {
		super(level, x, y, z, 0.0, 0.0, 0.0, sprites.first());
		this.sprites = sprites;
		this.look = look;
		this.xd = xSpeed;
		this.yd = ySpeed;
		this.zd = zSpeed;
		this.friction = look.friction();
		this.gravity = 0;
		this.hasPhysics = false;   // minecrafts own bumping into blocks is off, move() down below does it the smoke way
		this.setSize(0.3F, 0.3F);
		this.spreadAngle = this.random.nextFloat() * (float) (Math.PI * 2);
		this.lifetime = look.life() + this.random.nextInt(Math.max(1, look.life() / 3));
		this.alpha = look.alpha();
		// every puff is turned a random way (and maybe mirrored) and spins its own speed so they dont all look the same
		this.roll = this.oRoll = this.random.nextFloat() * (float) (Math.PI * 2);
		this.spin = (this.random.nextFloat() * 2 - 1) * look.spin();
		this.uvFlip = UvFlip.randomHorizontal(this.random);
		// a tiny sideways drift so the cloud slowly pulls apart like its in moving air
		this.driftX = (this.random.nextFloat() * 2 - 1) * 0.0015F;
		this.driftZ = (this.random.nextFloat() * 2 - 1) * 0.0015F;
		float shade = look.glow() ? 1F : 0.82F + this.random.nextFloat() * 0.18F;
		this.setColor(shade, shade, shade);
		if (!toThirdPerson() && look.stick() > 0) attach();
	}

	// ---- third person ----
	// the server spawns the flash and smoke where the FIRST person gun has its muzzle. when the
	// shooter is being looked at in third person (somebody else, or u in f5) the gun is in their
	// hands instead, so the whole burst gets moved over to the end of that barrel.
	// the flash always comes first and sits exactly on the servers muzzle spot, so it works out how
	// far to move and the smoke that comes right after it moves the same amount
	private static Vec3 shiftFrom, shiftBy;
	private static long shiftTime;
	private static Player shiftHolder;
	private Vec3 thirdOffset;   // where this one sits compared to the third person muzzle, if its stuck to it

	private boolean toThirdPerson() {
		Vec3 here = new Vec3(this.x, this.y, this.z);
		long now = this.level.getGameTime();
		if (look == FLASH) {
			shiftBy = null;
			Player shooter = null;
			double closest = 3.0 * 3.0;
			for (Player player : this.level.players()) {
				double distance = player.getEyePosition().distanceToSqr(here);
				if (distance < closest) {
					closest = distance;
					shooter = player;
				}
			}
			Vec3 muzzle = shooter == null ? null : GunThirdPerson.muzzle(shooter.getId());
			if (muzzle == null) return false;
			shiftFrom = here;
			shiftBy = muzzle.subtract(here);
			shiftTime = now;
			shiftHolder = shooter;
		} else if (shiftBy == null || Math.abs(now - shiftTime) > 1 || here.distanceToSqr(shiftFrom) > 5.0 * 5.0) {
			return false;
		}
		this.setPos(this.x + shiftBy.x, this.y + shiftBy.y, this.z + shiftBy.z);
		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;
		if (look.stick() > 0) {
			this.holder = shiftHolder;
			this.thirdOffset = here.subtract(shiftFrom);
		}
		return true;
	}

	// finds who shot (the closest player to where the flash spawned) and remembers where the flash
	// is compared to their eyes, so it can follow the gun if they walk or turn
	private void attach() {
		Vec3 here = new Vec3(this.x, this.y, this.z);
		double closest = 3.0 * 3.0;
		for (Player player : this.level.players()) {
			double distance = player.getEyePosition().distanceToSqr(here);
			if (distance < closest) {
				closest = distance;
				this.holder = player;
			}
		}
		if (this.holder == null) return;
		Vec3 forward = this.holder.getViewVector(1F);
		Vec3 right = rightOf(forward);
		Vec3 offset = here.subtract(this.holder.getEyePosition());
		this.holdRight = offset.dot(right);
		this.holdUp = offset.dot(right.cross(forward));
		this.holdForward = offset.dot(forward);
	}

	private static Vec3 rightOf(Vec3 forward) {
		Vec3 right = forward.cross(new Vec3(0, 1, 0));
		// looking straight up or down there is no "right" so just pick one
		return right.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : right.normalize();
	}

	// puts it back on the muzzle. runs every frame so its smooth even when ur sprinting
	// once its stick time is up it lets go and floats off from wherever the muzzle was
	private void follow(float partialTick) {
		if (this.holder == null || !this.holder.isAlive() || this.age >= look.stick()) return;
		if (this.thirdOffset != null) {
			// third person: stay on the end of the barrel thats in their hands
			Vec3 muzzle = GunThirdPerson.muzzle(this.holder.getId());
			if (muzzle == null) return;
			this.x = this.xo = muzzle.x + this.thirdOffset.x;
			this.y = this.yo = muzzle.y + this.thirdOffset.y;
			this.z = this.zo = muzzle.z + this.thirdOffset.z;
			return;
		}
		Vec3 forward = this.holder.getViewVector(partialTick);
		Vec3 right = rightOf(forward);
		Vec3 spot = this.holder.getEyePosition(partialTick)
				.add(right.scale(this.holdRight)).add(right.cross(forward).scale(this.holdUp)).add(forward.scale(this.holdForward));
		this.x = this.xo = spot.x;
		this.y = this.yo = spot.y;
		this.z = this.zo = spot.z;
	}

	@Override
	public Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	// 0 at spawn, 1 when it dies
	private float done(float partialTick) {
		return Math.min((this.age + partialTick) / this.lifetime, 1F);
	}

	@Override
	public float getQuadSize(float partialTick) {
		float done = done(partialTick);
		// grows fast at the start then slows down, like real smoke spreading out
		float grown = 1F - (1F - done) * (1F - done);
		return (look.startSize() + (look.endSize() - look.startSize()) * grown) * 0.5F;
	}

	@Override
	protected int getLightCoords(float partialTick) {
		return look.glow() ? LightCoordsUtil.FULL_BRIGHT : super.getLightCoords(partialTick);
	}

	// picks the flipbook frame for how old it is. theres no fading between frames here on purpose:
	// minecraft doesnt draw any pixel of a particle thats under 10% solid, so a frame fading in
	// popped on in chunks and the smoke flickered. the in between frames are real pictures now
	// (tools/vfx/cut_flipbooks.py makes them) so it still plays smooth
	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
		follow(partialTick);
		List<TextureAtlasSprite> frames = sprites.getSprites();
		float done = done(partialTick);
		this.sprite = frames.get(Math.min(Math.round(done * (frames.size() - 1)), frames.size() - 1));
		// fade out over the last third so it doesnt just pop
		this.alpha = look.alpha() * Math.min(1F, (1F - done) * 3F);
		super.extract(state, camera, partialTick);
	}

	// ---- smoke doesnt go through walls ----
	// when a puff runs into a block it stops going that way and the speed it had rolls out
	// sideways along the wall instead (every puff its own way), like real smoke hitting a wall and
	// spreading out flat. minecrafts normal particle bumping just freezes the particle so this is
	// done by hand. the flash is stuck on the gun so it doesnt do any of this
	private static final float SPREAD = 0.6F;   // how much of the speed it keeps when it turns along the wall
	private final float spreadAngle;

	@Override
	public void move(double xa, double ya, double za) {
		if (look.glow() || (xa == 0 && ya == 0 && za == 0)) {
			super.move(xa, ya, za);
			return;
		}
		Vec3 can = Entity.collideBoundingBox(CollisionContext.positionContext(this.y), new Vec3(xa, ya, za), this.getBoundingBox(), this.level, List.of());
		if (can.x != 0 || can.y != 0 || can.z != 0) {
			this.setBoundingBox(this.getBoundingBox().move(can));
			this.setLocationFromBoundingbox();
		}
		double sideA = Math.cos(this.spreadAngle) * SPREAD, sideB = Math.sin(this.spreadAngle) * SPREAD;
		if (can.x != xa) {
			double lost = Math.abs(this.xd);
			this.xd = 0;
			this.yd += sideA * lost;
			this.zd += sideB * lost;
		}
		if (can.z != za) {
			double lost = Math.abs(this.zd);
			this.zd = 0;
			this.yd += sideA * lost;
			this.xd += sideB * lost;
		}
		if (can.y != ya) {
			// floor or ceiling: it rolls out flat
			double lost = Math.abs(this.yd);
			this.yd = 0;
			this.xd += sideA * lost;
			this.zd += sideB * lost;
		}
	}

	@Override
	public void tick() {
		this.oRoll = this.roll;
		super.tick();
		if (this.removed) return;
		this.roll += this.spin;
		this.yd += look.rise();
		this.xd += this.driftX;
		this.zd += this.driftZ;
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
