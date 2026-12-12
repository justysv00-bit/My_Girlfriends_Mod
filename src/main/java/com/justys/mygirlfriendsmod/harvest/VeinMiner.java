package com.justys.mygirlfriendsmod.harvest;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Vein mining: hold Shift and mine an ore with a pickaxe, and every touching ore of the same
 * kind comes out too. Iron and deepslate iron count as the same vein.
 *
 * <p>Runs on the server only. Ores are broken with {@link BulkBreak}, the normal break path,
 * so the pickaxe's tier still matters (a stone pickaxe gets nothing from diamond ore),
 * Fortune and Silk Touch work, and each ore costs durability and drops its usual XP.
 */
public final class VeinMiner {
	private VeinMiner() {}

	/** Most ores one break will mine. A big vanilla vein is about 20. */
	public static final int MAX_ORES = 64;
	/** How far (in blocks, any direction) from the first ore we follow the vein. */
	public static final int MAX_REACH = 8;

	/** Ore families from the shared "c:" tags, so stone and deepslate versions (and other mods' ores) join up. */
	private static final List<TagKey<Block>> FAMILIES = List.of(
			ConventionalBlockTags.COAL_ORES,
			ConventionalBlockTags.COPPER_ORES,
			ConventionalBlockTags.IRON_ORES,
			ConventionalBlockTags.GOLD_ORES,
			ConventionalBlockTags.REDSTONE_ORES,
			ConventionalBlockTags.LAPIS_ORES,
			ConventionalBlockTags.DIAMOND_ORES,
			ConventionalBlockTags.EMERALD_ORES,
			ConventionalBlockTags.QUARTZ_ORES,
			ConventionalBlockTags.NETHERITE_SCRAP_ORES);

	public static void initialize() {
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
				onBlockBroken(serverLevel, serverPlayer, pos, state);
			}
		});
	}

	private static void onBlockBroken(ServerLevel level, ServerPlayer player, BlockPos origin, BlockState state) {
		if (BulkBreak.isBreaking()) return;
		if (!state.is(ConventionalBlockTags.ORES)) return;
		if (!player.isShiftKeyDown() || player.isCreative() || player.isSpectator()) return;
		if (!BulkBreak.canKeepUsing(player.getMainHandItem(), ItemTags.PICKAXES)) return;
		// Only chain if this pickaxe could actually harvest the ore; otherwise we'd just destroy the vein.
		if (!player.hasCorrectToolForDrops(state)) return;

		Predicate<BlockState> sameVein = sameVein(state);
		List<BlockPos> ores = findVein(level, origin, sameVein);
		if (ores.isEmpty()) return;

		BulkBreak.breakAll(level, player, ores, sameVein, ItemTags.PICKAXES, origin);
	}

	private static Predicate<BlockState> sameVein(BlockState state) {
		for (TagKey<Block> family : FAMILIES) {
			if (state.is(family)) return s -> s.is(family);
		}
		Block block = state.getBlock();
		return s -> s.is(block);
	}

	/** Every matching ore touching the first one (corners count), nearest first. */
	private static List<BlockPos> findVein(ServerLevel level, BlockPos origin, Predicate<BlockState> sameVein) {
		List<BlockPos> ores = new ArrayList<>();
		Set<BlockPos> seen = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		seen.add(origin);
		queue.add(origin);

		while (!queue.isEmpty() && ores.size() < MAX_ORES) {
			BlockPos current = queue.poll();
			for (int dx = -1; dx <= 1; dx++) {
				for (int dy = -1; dy <= 1; dy++) {
					for (int dz = -1; dz <= 1; dz++) {
						if (dx == 0 && dy == 0 && dz == 0) continue;
						BlockPos next = current.offset(dx, dy, dz);
						if (Math.abs(next.getX() - origin.getX()) > MAX_REACH
								|| Math.abs(next.getY() - origin.getY()) > MAX_REACH
								|| Math.abs(next.getZ() - origin.getZ()) > MAX_REACH) continue;
						if (!seen.add(next)) continue;
						if (ores.size() < MAX_ORES && sameVein.test(level.getBlockState(next))) {
							ores.add(next);
							queue.add(next);
						}
					}
				}
			}
		}
		ores.sort(Comparator.comparingDouble(p -> p.distSqr(origin)));
		return ores;
	}
}
