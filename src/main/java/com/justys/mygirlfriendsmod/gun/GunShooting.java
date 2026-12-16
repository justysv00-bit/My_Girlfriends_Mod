package com.justys.mygirlfriendsmod.gun;

import com.justys.mygirlfriendsmod.item.GrenadeLauncherItem;
import com.justys.mygirlfriendsmod.item.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.BlockPos;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.block.ModBlocks;
import com.justys.mygirlfriendsmod.item.GunItem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// the server side of the guns: this is where a shot actually hits stuff and where ammo goes up and down
// the client says "i fired" or "a reload step finished" (GunActionPayload) and the server checks it and does it
public final class GunShooting {
	private GunShooting() {}

	public static void initialize() {
		GunParticles.initialize();
		GunSounds.initialize();
		GunEntities.initialize();
		// anything that gets hurt by an explosion bleeds: my grenades but tnt and creepers too
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			if (blocked || damageTaken <= 0 || !source.is(DamageTypeTags.IS_EXPLOSION)) return;
			if (!(entity.level() instanceof ServerLevel level)) return;
			if (bleeds(entity)) blast(level, entity, source.getSourcePosition(), damageTaken);
			blown(entity, source.getSourcePosition(), false);
		});
		// that one doesnt get called for the hit that kills, this one does
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (!source.is(DamageTypeTags.IS_EXPLOSION) || !(entity.level() instanceof ServerLevel level)) return;
			if (bleeds(entity)) blast(level, entity, source.getSourcePosition(), 20F);
			blown(entity, source.getSourcePosition(), true);
		});
		PayloadTypeRegistry.serverboundPlay().register(GunActionPayload.TYPE, GunActionPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(GunActionPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			context.server().execute(() -> {
				if (payload.action() == GunActionPayload.FIRE) fire(player, false);
				else if (payload.action() == GunActionPayload.FIRE_AIMED) fire(player, true);
				else if (payload.action() == GunActionPayload.RELOAD) reload(player);
			});
		});
		// gun animations: a client says what clip it started and everybody who can see that player gets told
		PayloadTypeRegistry.serverboundPlay().register(GunAnimPayload.TYPE, GunAnimPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(GunAnimPayload.TYPE, GunAnimPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(GoreHitPayload.TYPE, GoreHitPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(GoreRayPayload.TYPE, GoreRayPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(GunAnimPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			context.server().execute(() -> {
				GunAnimPayload out = new GunAnimPayload(player.getId(), payload.gun(), payload.clip());
				for (ServerPlayer watcher : PlayerLookup.tracking(player)) {
					if (watcher != player && ServerPlayNetworking.canSend(watcher, GunAnimPayload.TYPE)) ServerPlayNetworking.send(watcher, out);
				}
			});
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> tick());
		MyGirlfriendsMod.LOGGER.info("Registered guns");
	}

	// how many glass blocks 1 pellet can go through before it stops
	private static final int MAX_GLASS_PER_PELLET = 4;

	// every kind of glass (blocks, panes, stained, tinted, other mods glass) breaks when its shot, except ours
	private static boolean breaksWhenShot(BlockState state) {
		if (state.is(ModBlocks.BULLETPROOF_GLASS)) return false;
		return state.is(ConventionalBlockTags.GLASS_BLOCKS) || state.is(ConventionalBlockTags.GLASS_PANES)
				|| BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().contains("glass");
	}

	// ---- how tough stuff is ----
	// how much punch a bullet loses going through 1 whole block of this. its how hard the block is
	// to mine times what kind of stuff it is:
	//   leaves 0.16, wool 0.8, dirt and sand 0.75, planks and logs 2
	// then it gets multiplied by how far the bullet actually goes through (a door is 3 pixels thick)
	// stone and metal (anything u need a pickaxe for) always stop the bullet, it breaks on them no
	// matter how thin they are. same for bedrock and bulletproof glass
	private static double toughness(ServerLevel level, BlockPos pos, BlockState state) {
		float hardness = state.getDestroySpeed(level, pos);
		if (hardness < 0 || state.is(ModBlocks.BULLETPROOF_GLASS)) return Double.POSITIVE_INFINITY;
		if (isMetal(state) || state.is(BlockTags.MINEABLE_WITH_PICKAXE)) return Double.POSITIVE_INFINITY;   // stone and metal
		double kind = 1.0;                                                // wood, wool, and anything else
		if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) kind = 1.5;         // dirt, sand, gravel
		else if (state.is(BlockTags.MINEABLE_WITH_HOE)) kind = 0.8;       // leaves, hay
		return hardness * kind;
	}

	// bullets hit full strength out to half the guns range, then softer and softer down to about a
	// third at the very end of the range
	private static double falloff(double distance, double range) {
		double far = (distance - range * 0.5) / (range * 0.5);
		return far <= 0 ? 1.0 : 1.0 - 0.65 * Math.min(1.0, far);
	}

	// what a bullet leaves on a block where it went in or came out: bits of the block, a hole stuck
	// on that face (the kind depends on the block), and a little dust cloud if dust is true
	private static void mark(ServerLevel level, RandomSource random, BlockState state, Vec3 at, Vec3 face, double holeSize, boolean dust) {
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), at.x, at.y, at.z, 5, 0.05, 0.05, 0.05, 0.0);
		if (dust) puff(level, GunParticles.WISP, at.add(face.scale(0.06)), face, 0.06);
		SimpleParticleType hole = holeFor(state, isMetal(state));
		// glass cracks spread out way wider than a hole in a wall and theyre thin so they need to be bigger to see
		double size = holeSize * (hole == GunParticles.HOLE_GLASS ? 2.6 : 1.0);
		puff(level, hole, at.add(face.scale(0.004 + random.nextDouble() * 0.004)), face, size * (0.8 + random.nextDouble() * 0.4));
	}

	private static boolean isMetal(BlockState state) {
		String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
		for (String word : new String[] {"iron", "gold", "copper", "netherite", "anvil", "chain", "cauldron", "hopper", "lantern", "bell", "rail"}) {
			if (name.contains(word)) return true;
		}
		return false;
	}

	// which bullet hole picture goes on this block
	private static SimpleParticleType holeFor(BlockState state, boolean metal) {
		if (metal) return GunParticles.HOLE_METAL;
		if (BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().contains("glass")) return GunParticles.HOLE_GLASS;
		if (state.is(BlockTags.MINEABLE_WITH_AXE)) return GunParticles.HOLE_WOOD;
		return GunParticles.HOLE_STONE;
	}

	// one particle that starts at a spot and moves in a direction at a speed (blocks per tick)
	private static void puff(ServerLevel level, SimpleParticleType type, Vec3 at, Vec3 direction, double speed) {
		Vec3 d = direction.normalize();
		// count 0 is how u give a particle an exact velocity
		level.sendParticles(type, at.x, at.y, at.z, 0, d.x, d.y, d.z, speed);
	}

	private static void reload(ServerPlayer player) {
		ItemStack stack = player.getMainHandItem();
		if (!(stack.getItem() instanceof GunItem gun)) return;
		int ammo = GunItem.ammo(stack), capacity = gun.stats().capacity();
		if (ammo >= capacity) return;
		stack.set(GunItem.AMMO, Math.min(capacity, ammo + gun.stats().reloadStep()));
		// a shell going in for the guns that load 1 at a time, the click of the action for the rest
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
				gun.stats().reloadStep() < capacity ? GunSounds.SHELL_LOAD : GunSounds.LEVER, SoundSource.PLAYERS, 0.8F, 0.95F + player.getRandom().nextFloat() * 0.1F);
	}

	// ---- blood ----
	// stuff with no blood in it doesnt bleed: skeletons, golems, slimes, things made of fire or air...
	private static final String[] NO_BLOOD = {"skeleton", "stray", "bogged", "golem", "slime", "magma", "blaze", "breeze", "wither",
			"shulker", "vex", "allay", "armor_stand", "creaking", "phantom", "ghast", "ender_dragon", "mannequin", "parched", "sulfur"};

	private static boolean bleeds(Entity entity) {
		if (!(entity instanceof LivingEntity)) return false;
		// cant be hurt (creative players and such) = no blood
		if (entity.isInvulnerable() || entity instanceof net.minecraft.world.entity.player.Player other && other.getAbilities().invulnerable) return false;
		String name = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
		for (String dry : NO_BLOOD) {
			if (name.contains(dry)) return false;
		}
		return true;
	}

	// what kind of hit, the client makes more or less blood for each (client/BloodParticle.Burst)
	private static final int BLEED_LIGHT = 1, BLEED_PELLET = 2, BLEED_BALL_IN = 3, BLEED_EXIT = 4, BLEED_HEAD_IN = 5, BLEED_HEAD_EXIT = 6;
	private static final int MAX_BLEEDS_PER_SHOT = 14;

	// blood comes out of a wound. just 1 particle gets sent: where, which way the blood sprays OUT
	// of the body there, and what kind of hit (it rides in the speed). the client does the rest
	private static void bleed(ServerLevel level, Vec3 at, Vec3 spray, int kind) {
		Vec3 d = spray.normalize();
		// the "true" sends it to everybody up to 512 blocks away not just 32, u can shoot further than that
		level.sendParticles(GunParticles.BLOOD_BURST, true, false, at.x, at.y, at.z, 0, d.x, d.y, d.z, (double) kind);
	}

	// how long a dead body lies there before it goes, ticks (minecraft does 20). mixin/LivingEntityMixin uses it
	public static final int BODY_STAYS = 600;
	private static final int STUMBLES = 22;          // ticks something cant walk while it stumbles from a shot that didnt put it down
	private static final int FLOORED = 90;           // ticks something stays down after a shot in the leg
	private static final double LEG_PART = 0.42;     // the bottom this much of a body is its legs
	private static final int MAX_GORE_PER_BODY = 4;  // wounds 1 shot can leave on 1 body (a shotgun hits it 10 times)

	// tell everybody who can see a body that it got hit, their game does the wound / chunks / ragdoll
	private static void gore(Entity target, Vec3 at, Vec3 direction, int flags) {
		if (!bleeds(target)) flags |= GoreHitPayload.DRY;
		GoreHitPayload hit = new GoreHitPayload(target.getId(), (float) at.x, (float) at.y, (float) at.z,
				(float) direction.x, (float) direction.y, (float) direction.z, flags);
		for (ServerPlayer watcher : PlayerLookup.tracking(target)) {
			if (ServerPlayNetworking.canSend(watcher, GoreHitPayload.TYPE)) ServerPlayNetworking.send(watcher, hit);
		}
		// tracking() doesnt count the body itself, and a player wants to see their own wounds too
		if (target instanceof ServerPlayer self && ServerPlayNetworking.canSend(self, GoreHitPayload.TYPE)) ServerPlayNetworking.send(self, hit);
	}

	// an explosion hit a body
	private static void blown(LivingEntity hurt, Vec3 from, boolean dead) {
		Vec3 middle = hurt.getBoundingBox().getCenter();
		Vec3 away = from == null ? new Vec3(0, 1, 0) : middle.subtract(from);
		away = away.lengthSqr() < 1.0E-4 ? new Vec3(0, 1, 0) : away.normalize();
		gore(hurt, middle.subtract(away.scale(hurt.getBbWidth() * 0.5)), away, GoreHitPayload.BLAST | (dead ? GoreHitPayload.DEAD : 0));
	}

	// shot in the leg and still alive: it goes down. it cant walk till it gets back up.
	// shot anywhere else and still alive: it stumbles, so it stops walking for a second while it gets its feet back
	private static boolean floor(Entity target, Vec3 at) {
		if (!(target instanceof Mob mob) || !mob.isAlive()) return false;
		if (at.y > target.getY() + target.getBbHeight() * LEG_PART) {
			mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, STUMBLES, 10, false, false));
			mob.getNavigation().stop();
			return false;
		}
		mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, FLOORED, 10, false, false));
		mob.getNavigation().stop();
		DOWN.put(mob, mob.level().getGameTime() + FLOORED);
		return true;
	}

	// everything thats been shot off its feet rn and when it gets back up (game time). its on every
	// players screen as a ragdoll lying on the floor round where the mob is, but the mobs real box is
	// still stood up straight, so a shot at the body on the floor would go right past it. lying()
	// gives these a low wide box for bullets so u can keep shooting them while theyre down
	private static final Map<Mob, Long> DOWN = new java.util.WeakHashMap<>();
	private static final double LYING_WIDE = 1.2, LYING_TALL = 0.6;

	private static EntityHitResult lying(ServerLevel level, Vec3 from, Vec3 to, double nearer) {
		EntityHitResult found = null;
		long now = level.getGameTime();
		for (Map.Entry<Mob, Long> entry : DOWN.entrySet()) {
			Mob mob = entry.getKey();
			if (entry.getValue() < now || mob.level() != level || !mob.isAlive()) continue;
			AABB box = new AABB(mob.getX() - LYING_WIDE, mob.getY(), mob.getZ() - LYING_WIDE, mob.getX() + LYING_WIDE, mob.getY() + LYING_TALL, mob.getZ() + LYING_WIDE);
			Vec3 at = box.clip(from, to).orElse(null);
			if (at == null || from.distanceToSqr(at) >= nearer) continue;
			nearer = from.distanceToSqr(at);
			found = new EntityHitResult(mob, at);
		}
		return found;
	}

	// an explosion tore into something: blood gets thrown AWAY from the blast, off the side of the
	// body facing away from it, plus some straight up. the more it hurt the more blood
	private static void blast(ServerLevel level, LivingEntity hurt, Vec3 from, float damage) {
		Vec3 middle = hurt.getBoundingBox().getCenter();
		Vec3 away = from == null ? new Vec3(0, 1, 0) : middle.subtract(from);
		away = away.lengthSqr() < 1.0E-4 ? new Vec3(0, 1, 0) : away.normalize();
		RandomSource random = level.getRandom();
		double wide = hurt.getBbWidth() * 0.4, tall = hurt.getBbHeight() * 0.3;
		int lots = damage >= 12 ? 3 : damage >= 5 ? 2 : 1;
		for (int i = 0; i < lots; i++) {
			// a different spot on the body each, flung out and up
			Vec3 at = middle.add(away.scale(wide)).add((random.nextDouble() - 0.5) * wide, (random.nextDouble() - 0.5) * 2 * tall, (random.nextDouble() - 0.5) * wide);
			Vec3 way = away.add(random.nextGaussian() * 0.35, 0.35 + random.nextDouble() * 0.5, random.nextGaussian() * 0.35);
			bleed(level, at, way, i == 0 && damage >= 12 ? BLEED_HEAD_EXIT : BLEED_EXIT);
		}
		// and a smaller lot off the side facing the blast
		bleed(level, middle.subtract(away.scale(wide)), away.scale(-1).add(0, 0.6, 0), BLEED_BALL_IN);
	}

	// where the bullet would come out the back of whatever it hit (pulled in a bit, the hit box
	// is fatter than the body)
	private static Vec3 exitWound(Entity target, Vec3 at, Vec3 direction) {
		Vec3 out = target.getBoundingBox().clip(at.add(direction.scale(8.0)), at).orElse(at.add(direction.scale(0.4)));
		return at.add(direction.scale(Math.max(0.25, Math.min(1.2, out.distanceTo(at) * 0.85))));
	}

	// headshots: the top HEAD_PART of a mob or player is its head, a bullet there does HEADSHOT times the damage
	// a player has 20 health so with the gun damages in item/ModItems its 1 shot in the head and 2 in the chest
	// (with no armor on, armor makes it take more)
	private static final double HEAD_PART = 0.25;
	private static final float HEADSHOT = 2.0F;

	// how fast the grenade leaves the launcher, blocks per tick (a thrown snowball is 1.5)
	private static final float GRENADE_SPEED = 1.7F;

	// aiming down the sights makes the pellets spread this much less
	private static final double AIMED_SPREAD = 0.4;

	private static void fire(ServerPlayer player, boolean aimed) {
		ItemStack stack = player.getMainHandItem();
		if (!(stack.getItem() instanceof GunItem gun) || player.isSpectator()) return;
		int ammo = GunItem.ammo(stack);
		if (ammo <= 0 || player.getCooldowns().isOnCooldown(stack)) return;
		stack.set(GunItem.AMMO, ammo - 1);
		GunItem.Stats stats = gun.stats();
		player.getCooldowns().addCooldown(stack, 3 + stats.delay());   // so a hacked client cant fire 100 times a tick
		if (stats.delay() > 0) {
			// a flintlock: the hammer drops now (click) and the shot goes off a few ticks later, see tick()
			player.level().playSound(null, player.getX(), player.getY(), player.getZ(), GunSounds.DRY_FIRE, SoundSource.PLAYERS, 0.7F, 1.15F);
			WAITING.add(new Waiting(player, stack, aimed, stats.delay()));
			return;
		}
		shoot(player, gun, aimed);
	}

	// a shot thats been triggered but hasnt gone off yet
	private static final class Waiting {
		final ServerPlayer player;
		final ItemStack stack;
		final boolean aimed;
		int ticks;

		Waiting(ServerPlayer player, ItemStack stack, boolean aimed, int ticks) {
			this.player = player;
			this.stack = stack;
			this.aimed = aimed;
			this.ticks = ticks;
		}
	}

	private static final List<Waiting> WAITING = new ArrayList<>();

	// runs every server tick, counts the waiting shots down and fires them
	// it shoots where ur aiming when it goes off, not where u were aiming when u pulled the trigger
	private static void tick() {
		for (Iterator<Waiting> it = WAITING.iterator(); it.hasNext();) {
			Waiting shot = it.next();
			if (--shot.ticks > 0) continue;
			it.remove();
			if (shot.player.isRemoved() || !shot.player.isAlive()) continue;
			if (shot.player.getMainHandItem() == shot.stack && shot.stack.getItem() instanceof GunItem gun) {
				shoot(shot.player, gun, shot.aimed);
			} else if (shot.stack.getItem() instanceof GunItem) {
				// they switched to something else before it went off, so it never fired: give the shot back
				shot.stack.set(GunItem.AMMO, GunItem.ammo(shot.stack) + 1);
			}
		}
	}

	// the shot itself: the pellets, the damage, the holes, the flash and smoke and the bang
	private static void shoot(ServerPlayer player, GunItem gun, boolean aimed) {
		GunItem.Stats stats = gun.stats();
		ServerLevel level = player.level();
		RandomSource random = level.getRandom();
		Vec3 eye = player.getEyePosition();
		Vec3 look = player.getViewVector(1.0F);
		// 2 directions sideways to the aim so the pellets can spread out
		Vec3 right = look.cross(new Vec3(0, 1, 0));
		right = right.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : right.normalize();
		Vec3 up = right.cross(look).normalize();
		double spread = Math.tan(Math.toRadians(stats.spread())) * (aimed ? AIMED_SPREAD : 1.0);

		// every pellet is a straight line from the eye. it stops in the first mob it touches, and blocks
		// it either goes through or stops in depending on how tough they are
		// the damage gets added up per mob and dealt once cause a mob only takes 1 hit at a time
		Map<Entity, Float> damage = new HashMap<>();
		Map<Entity, Integer> bled = new HashMap<>();   // how many pellets of this shot hit each body
		List<Object[]> wounds = new ArrayList<>();     // {body, where, which way} of every hit, for the gore after
		List<Vec3> stops = new ArrayList<>();          // where every pellet ended up, for shooting bodies on the floor (GoreRayPayload)
		int bleeds = 0;
		boolean hitSoundPlayed = false;
		double holeSize = stats.pellets() > 1 ? 0.1 : 0.19;   // 1 big ball makes a bigger hole than a pellet
		if (gun instanceof GrenadeLauncherItem) {
			// the grenade launcher doesnt shoot bullets, it lobs a grenade that drops as it flies and
			// blows up where it lands (gun/GrenadeEntity). aim up a bit to reach further
			GrenadeEntity grenade = new GrenadeEntity(level, player, new ItemStack(ModItems.GRENADE));
			Vec3 from = eye.add(look.scale(0.6)).add(right.scale(aimed ? 0 : 0.2)).add(up.scale(-0.12));
			grenade.setPos(from.x, from.y, from.z);
			grenade.shoot(look.x, look.y, look.z, GRENADE_SPEED, stats.spread() * (aimed ? (float) AIMED_SPREAD : 1F));
			level.addFreshEntity(grenade);
		}
		for (int i = 0; i < stats.pellets(); i++) {
			Vec3 direction = look.add(right.scale(random.nextGaussian() * 0.5 * spread)).add(up.scale(random.nextGaussian() * 0.5 * spread)).normalize();
			Vec3 end = eye.add(direction.scale(stats.range()));
			// the bullet flies in a straight line and goes through blocks till it runs out of punch.
			// glass smashes (thats the 1 thing bullets break), everything else the bullet just goes
			// through and leaves a hole on both sides, the block stays. power is how much punch is left
			Vec3 from = eye;
			Vec3 stop = end;
			double power = stats.pierce();
			int smashed = 0;
			for (int step = 0; step < 24; step++) {
				BlockHitResult block = level.clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
				Vec3 to = block.getType() == HitResult.Type.MISS ? end : block.getLocation();
				stop = to;
				// anybody standing in this bit of the line gets hit first and the bullet stops in them.
				// not dead bodies tho: the body is a ragdoll lying somewhere else by now, whats left
				// standing here is a see thru box. the clients sort out hits on those (GoreRayPayload)
				EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, from, to, new AABB(from, to).inflate(1.0),
						entity -> entity.isPickable() && !entity.isSpectator() && !(entity instanceof LivingEntity body && body.isDeadOrDying()), from.distanceToSqr(to));
				// something lying on the floor after a leg shot: its low wide box counts too
				EntityHitResult low = lying(level, from, to, hit == null ? from.distanceToSqr(to) : from.distanceToSqr(hit.getLocation()));
				if (low != null) hit = low;
				if (hit != null) {
					Vec3 at = hit.getLocation();
					stop = at;
					float hurt = stats.damage() * (float) (falloff(at.distanceTo(eye), stats.range()) * Math.max(0.3, power / stats.pierce()));
					// a hit in the head does double. the head is the top quarter of whatever got hit
					Entity target = hit.getEntity();
					boolean head = target instanceof LivingEntity && at.y >= target.getY() + target.getBbHeight() * (1 - HEAD_PART);
					if (head) hurt *= HEADSHOT;
					damage.merge(target, hurt, Float::sum);
					if (target instanceof LivingEntity) wounds.add(new Object[] {target, at, direction});
					level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, head ? 10 : 3, 0.1, 0.1, 0.1, 0.1);
					if (bleeds(target) && bleeds < MAX_BLEEDS_PER_SHOT) {
						Vec3 back = direction.scale(-1);
						if (stats.pellets() == 1) {
							// a ball: blood pops out the front where it went in, and way more blows out the back
							bleed(level, at, back, head ? BLEED_HEAD_IN : BLEED_BALL_IN);
							bleed(level, exitWound(target, at, direction), direction, head ? BLEED_HEAD_EXIT : BLEED_EXIT);
							bleeds += 2;
						} else {
							// shot: the first few pellets in the same body bleed proper, the next few a
							// little, the rest nothing. the 4th one in also blows 1 lot out the back
							int n = bled.merge(target, 1, Integer::sum);
							if (n <= 6) {
								bleed(level, at, back, n <= 3 ? BLEED_PELLET : BLEED_LIGHT);
								bleeds++;
							}
							if (n == 4) {
								bleed(level, exitWound(target, at, direction), direction, BLEED_EXIT);
								bleeds++;
							}
						}
					}
					break;
				}
				if (block.getType() == HitResult.Type.MISS) break;
				BlockPos pos = block.getBlockPos();
				BlockState state = level.getBlockState(pos);
				if (breaksWhenShot(state)) {
					// glass doesnt stop a bullet: it smashes and the pellet keeps going (up to a few panes)
					if (++smashed > MAX_GLASS_PER_PELLET) break;
					level.destroyBlock(pos, false, player);
					from = to;
					continue;
				}
				Vec3 face = Vec3.atLowerCornerOf(block.getDirection().getUnitVec3i());
				mark(level, random, state, to, face, holeSize, i < 3);
				// the sound of it hitting, only once per shot or a shotgun would be 8 sounds at once
				if (!hitSoundPlayed) {
					hitSoundPlayed = true;
					level.playSound(null, to.x, to.y, to.z, isMetal(state) ? GunSounds.HIT_METAL : GunSounds.HIT_WALL, SoundSource.BLOCKS, 1.2F, 0.9F + random.nextFloat() * 0.2F);
				}
				// how far it has to go through this block: shoot the same line backwards from the far
				// side and see where that hits. a door is thin so its way easier than a full block
				VoxelShape shape = state.getCollisionShape(level, pos);
				BlockHitResult back = shape.isEmpty() ? null : shape.clip(to.add(direction.scale(2.0)), to, pos);
				Vec3 exit = back == null ? to.add(direction.scale(0.5)) : back.getLocation();
				double cost = toughness(level, pos, state) * Math.max(0.05, exit.distanceTo(to));
				if (cost >= power) break;   // too tough, it stops in here
				power -= cost;
				if (back != null) {
					// it came out the other side: a hole there too and bits flying out the back
					Vec3 outFace = Vec3.atLowerCornerOf(back.getDirection().getUnitVec3i());
					mark(level, random, state, exit, outFace, holeSize, false);
				}
				from = exit.add(direction.scale(0.01));
				if (from.distanceToSqr(eye) >= stats.range() * stats.range()) break;
			}
			stops.add(stop);
		}
		damage.forEach((entity, amount) -> entity.hurtServer(level, player.damageSources().playerAttack(player), amount));
		if (!stops.isEmpty()) {
			float[] ends = new float[stops.size() * 3];
			for (int i = 0; i < stops.size(); i++) {
				ends[i * 3] = (float) stops.get(i).x;
				ends[i * 3 + 1] = (float) stops.get(i).y;
				ends[i * 3 + 2] = (float) stops.get(i).z;
			}
			GoreRayPayload ray = new GoreRayPayload((float) eye.x, (float) eye.y, (float) eye.z, ends, stats.pellets() == 1);
			for (ServerPlayer watcher : PlayerLookup.around(level, eye, 96)) {
				if (ServerPlayNetworking.canSend(watcher, GoreRayPayload.TYPE)) ServerPlayNetworking.send(watcher, ray);
			}
		}
		// now its known who died: tell the clients about every hit so they can do the wounds and ragdolls
		Map<Entity, Integer> told = new HashMap<>();
		for (Object[] wound : wounds) {
			Entity target = (Entity) wound[0];
			Vec3 at = (Vec3) wound[1];
			int nth = told.merge(target, 1, Integer::sum);
			if (nth > MAX_GORE_PER_BODY) continue;
			int flags = stats.pellets() == 1 ? GoreHitPayload.BALL : 0;
			if (!target.isAlive()) flags |= GoreHitPayload.DEAD;
			if (bled.getOrDefault(target, 0) >= 4) flags |= GoreHitPayload.HEAVY;
			if (nth == 1 && floor(target, at)) flags |= GoreHitPayload.KNOCKDOWN;
			gore(target, at, (Vec3) wound[2], flags);
		}

		// the flash and smoke come out the front of the gun: a bit right and down where the gun is held,
		// or right in the middle when ur aiming down the sights
		// if theres a wall right in front of u nothing gets spawned inside it or behind it: reach is how
		// far the smoke can start from ur eyes, out is how far out the muzzle is, room is the free space
		// past the muzzle. (the smoke also stops at blocks while it flies, client/GunParticle does that)
		BlockHitResult wall = level.clip(new ClipContext(eye, eye.add(look.scale(4)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		double reach = wall.getType() == HitResult.Type.MISS ? 4 : Math.max(0.3, wall.getLocation().distanceTo(eye) - 0.3);
		double out = Math.min(aimed ? 1.5 : 1.4, reach);
		double room = reach - out;
		Vec3 muzzle = aimed ? eye.add(look.scale(out)).add(up.scale(-0.07))
				: eye.add(look.scale(out)).add(right.scale(0.22)).add(up.scale(-0.14));
		puff(level, GunParticles.FLASH, muzzle, look, 0.02);
		// the first puff sits right on the muzzle and follows the gun for a moment (client/GunParticle does that part)
		puff(level, GunParticles.MUZZLE_SMOKE, muzzle.add(look.scale(Math.min(0.15, room))), look, 0.2);
		// the smoke is a lot of small clouds that all shoot AWAY from the shooter down the barrel line
		// at different speeds, so it turns into one long cone of smoke u can see the depth of
		// (the fast ones end up far away, the slow ones stay near the muzzle)
		int clouds = Math.round(stats.smoke() * 1.5F);
		for (int i = 0; i < clouds; i++) {
			double far = (i + random.nextDouble()) / clouds;                  // 0 = stays close, 1 = goes the furthest
			Vec3 direction = look.add(right.scale(random.nextGaussian() * 0.1)).add(up.scale(random.nextGaussian() * 0.1));
			Vec3 from = muzzle.add(look.scale(Math.min(random.nextDouble() * 0.4, room)));
			puff(level, GunParticles.SMOKE, from, direction, 0.25 + 1.5 * far * far);
		}
		// and thin smoke that hangs around in the same line after
		for (int i = 0; i < Math.max(2, stats.smoke() / 3); i++) {
			Vec3 direction = look.add(right.scale(random.nextGaussian() * 0.15)).add(up.scale(random.nextGaussian() * 0.15));
			puff(level, GunParticles.WISP, muzzle.add(look.scale(Math.min(0.3 + random.nextDouble() * 0.8, room))), direction, 0.1 + random.nextDouble() * 0.4);
		}
		// the flintlocks also puff out the pan on the side of the gun (up and away, not back at ur face)
		if (stats.smoke() >= 10) {
			Vec3 pan = aimed ? eye.add(look.scale(Math.min(1.1, reach))).add(right.scale(0.12)) : eye.add(look.scale(Math.min(1.1, reach))).add(right.scale(0.4)).add(up.scale(-0.12));
			puff(level, GunParticles.WISP, pan, up.add(right.scale(0.5)).add(look.scale(0.8)), 0.12);
		}
		// the gunshot. volume 5 means u can hear it from 80 blocks away
		level.playSound(null, eye.x, eye.y, eye.z, stats.sound(), SoundSource.PLAYERS, 5.0F, stats.pitch() * (0.96F + random.nextFloat() * 0.08F));
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
