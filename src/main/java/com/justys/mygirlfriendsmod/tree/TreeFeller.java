package com.justys.mygirlfriendsmod.tree;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tree felling: hold Shift and break the bottom log of a natural tree with an axe, and the
 * rest of the tree comes down with it.
 *
 * <p>Runs on the server only. Every extra log is broken through the player's own
 * {@code gameMode.destroyBlock}, the same path as a normal left-click break, so tool
 * durability, enchantments, hunger, stats, spawn protection and claim mods all behave
 * exactly as if the player had mined each log by hand.
 */
public final class TreeFeller {
	private TreeFeller() {}

	/** Most logs one felling will cut. Big jungle and dark oak trees stay well under this. */
	public static final int MAX_LOGS = 256;
	/** How far sideways (in blocks) from the stump we look for branches. */
	public static final int MAX_HORIZONTAL_REACH = 10;
	/** How many natural leaf / wart blocks must touch the logs before we call it a tree. */
	public static final int MIN_NATURAL_FOLIAGE = 3;

	/** True while we are breaking logs ourselves, so our own breaks don't start a new felling. */
	private static boolean felling = false;

	public static void initialize() {
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
				onLogBroken(serverLevel, serverPlayer, pos, state);
			}
		});
	}

	private static void onLogBroken(ServerLevel level, ServerPlayer player, BlockPos stump, BlockState state) {
		if (felling) return;
		if (!state.is(BlockTags.LOGS)) return;
		// Only while holding Shift (sneaking), so normal chopping stays one log at a time.
		// Creative and spectator are left alone so builds are safe.
		if (!player.isShiftKeyDown() || player.isCreative() || player.isSpectator()) return;
		if (!player.getMainHandItem().is(ItemTags.AXES)) return;
		// Only from the bottom: if there's a log underneath, this was a log in the middle of the trunk.
		if (level.getBlockState(stump.below()).is(BlockTags.LOGS)) return;

		List<BlockPos> logs = findTree(level, stump, state.getBlock());
		if (logs.isEmpty()) return;

		AABB area = new AABB(stump);
		felling = true;
		try {
			for (BlockPos log : logs) {
				if (!canKeepCutting(player.getMainHandItem())) break;
				if (!level.getBlockState(log).is(state.getBlock())) continue;
				if (player.gameMode.destroyBlock(log)) {
					area = area.minmax(new AABB(log));
				}
			}
		} finally {
			felling = false;
		}

		gatherDrops(level, area.inflate(1.0), stump);
	}

	/**
	 * Finds every log of the same kind connected to the stump (corners count, so acacia and
	 * dark oak branches are included), never below the stump. Returns an empty list when the
	 * logs don't touch natural leaves, which is how we tell a tree from a log cabin.
	 */
	private static List<BlockPos> findTree(ServerLevel level, BlockPos stump, Block wood) {
		List<BlockPos> logs = new ArrayList<>();
		Set<BlockPos> seen = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		seen.add(stump);
		queue.add(stump);
		int naturalFoliage = 0;

		while (!queue.isEmpty() && logs.size() < MAX_LOGS) {
			BlockPos current = queue.poll();
			// All 26 neighbours (corners included), but never below the stump.
			for (int dx = -1; dx <= 1; dx++) {
				for (int dy = -1; dy <= 1; dy++) {
					for (int dz = -1; dz <= 1; dz++) {
						if (dx == 0 && dy == 0 && dz == 0) continue;
						BlockPos next = current.offset(dx, dy, dz);
						if (next.getY() < stump.getY()) continue;
						if (Math.abs(next.getX() - stump.getX()) > MAX_HORIZONTAL_REACH
								|| Math.abs(next.getZ() - stump.getZ()) > MAX_HORIZONTAL_REACH) continue;
						if (!seen.add(next)) continue;
						if (level.getBlockState(next).is(wood) && logs.size() < MAX_LOGS) {
							logs.add(next);
							queue.add(next);
							naturalFoliage += countNaturalFoliage(level, next);
						}
					}
				}
			}
		}

		if (naturalFoliage < MIN_NATURAL_FOLIAGE) return List.of();
		// Bottom up, so the trunk goes first and the tree "falls" naturally.
		logs.sort(Comparator.comparingInt(BlockPos::getY));
		return logs;
	}

	/** Natural leaves (not placed by a player), or the wart blocks / shroomlights of nether trees. */
	private static int countNaturalFoliage(ServerLevel level, BlockPos log) {
		int count = 0;
		for (BlockPos neighbour : new BlockPos[] {
				log.above(), log.below(), log.north(), log.south(), log.east(), log.west()}) {
			BlockState s = level.getBlockState(neighbour);
			if (s.is(BlockTags.LEAVES)) {
				if (s.hasProperty(BlockStateProperties.PERSISTENT) && !s.getValue(BlockStateProperties.PERSISTENT)) {
					count++;
				}
			} else if (s.is(BlockTags.WART_BLOCKS) || s.is(Blocks.SHROOMLIGHT)) {
				count++;
			}
		}
		return count;
	}

	/** Keep going only while an axe is in hand and it has more than 1 use left (we never break her axe). */
	private static boolean canKeepCutting(ItemStack tool) {
		if (tool.isEmpty() || !tool.is(ItemTags.AXES)) return false;
		if (!tool.isDamageableItem()) return true;
		return tool.getMaxDamage() - tool.getDamageValue() > 1;
	}

	/** Moves the logs (and apples/sticks) that just dropped from up in the canopy down to the stump. */
	private static void gatherDrops(ServerLevel level, AABB area, BlockPos stump) {
		Vec3 target = Vec3.atBottomCenterOf(stump).add(0, 0.25, 0);
		for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, area, e -> e.getAge() == 0)) {
			item.setPos(target.x, target.y, target.z);
			item.setDeltaMovement(Vec3.ZERO);
		}
	}
}
