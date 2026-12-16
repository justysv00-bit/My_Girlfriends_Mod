package com.justys.mygirlfriendsmod.client;

import com.justys.mygirlfriendsmod.gun.GunParticles;
import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteSet;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import org.joml.Quaternionf;

// a bullet hole. its a particle that doesnt move and lies flat on the block that got hit
// the server sends which way the blocks face points and how big the hole is packed into the
// particles "speed" (the direction is the face, the length is the size) cause a simple particle
// has nowhere else to put it
public class BulletHoleParticle extends SingleQuadParticle {
	private static final int LIFE = 600;       // 30 seconds
	private static final int FADE = 60;        // fades out over the last 3

	public static void register() {
		ParticleProviderRegistry registry = ParticleProviderRegistry.getInstance();
		for (SimpleParticleType type : new SimpleParticleType[] {GunParticles.HOLE_STONE, GunParticles.HOLE_WOOD, GunParticles.HOLE_METAL, GunParticles.HOLE_GLASS}) {
			registry.register(type, BulletHoleParticle::provider);
		}
	}

	private static ParticleProvider<SimpleParticleType> provider(FabricSpriteSet sprites) {
		return (options, level, x, y, z, xSpeed, ySpeed, zSpeed, random) -> new BulletHoleParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites);
	}

	private final Quaternionf facing;
	private final BlockPos block;   // the block its stuck on

	private BulletHoleParticle(ClientLevel level, double x, double y, double z, double nx, double ny, double nz, FabricSpriteSet sprites) {
		super(level, x, y, z, 0.0, 0.0, 0.0, sprites.get(level.getRandom()));
		double size = Math.sqrt(nx * nx + ny * ny + nz * nz);
		if (size < 1.0E-4) { size = 0.2; ny = 1; }
		float fx = (float) (nx / size), fy = (float) (ny / size), fz = (float) (nz / size);
		this.xd = this.yd = this.zd = 0;
		this.gravity = 0;
		this.hasPhysics = false;
		this.lifetime = LIFE;
		this.quadSize = (float) size * 0.5F;
		// lie flat on the face and turn a random way so 2 holes with the same picture dont look the same
		this.facing = new Quaternionf().rotationTo(0, 0, 1, fx, fy, fz).rotateZ(this.random.nextFloat() * (float) (Math.PI * 2));
		this.block = BlockPos.containing(x - fx * 0.1, y - fy * 0.1, z - fz * 0.1);
		// the photos have a pale chipped rim, so color the hole like the block it is on (the same
		// color the block has on a map). the rim turns into chipped stone / wood / whatever and the
		// dark middle stays dark. glass has no map color so its cracks stay white
		int color = level.getBlockState(this.block).getMapColor(level, this.block).col;
		if (color != 0) {
			this.setColor(tint(color >> 16 & 255), tint(color >> 8 & 255), tint(color & 255));
		}
	}

	// a bit brighter than the block so the chipped edge still shows up on it
	private static float tint(int channel) {
		return Math.min(1F, channel / 255F * 1.15F + 0.08F);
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
		if (this.age++ >= this.lifetime) {
			this.remove();
			return;
		}
		// the block got broken so the hole goes with it
		if (this.age % 5 == 0 && this.level.getBlockState(this.block).isAir()) {
			this.remove();
			return;
		}
		this.alpha = Math.min(1F, (this.lifetime - this.age) / (float) FADE);
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
