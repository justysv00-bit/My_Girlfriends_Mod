package com.justys.mygirlfriendsmod.harvest;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Predicate;

/**
 * Shared by tree felling and vein mining: breaks a list of blocks as if the player mined each
 * one by hand, then pulls the drops to one spot.
 *
 * <p>Every block goes through {@code player.gameMode.destroyBlock}, the normal break path, so
 * durability, enchantments (Fortune, Silk Touch, Unbreaking), hunger, stats, spawn protection and
 * land-claim mods all apply to every block. Server thread only.
 */
public final class BulkBreak {
	private BulkBreak() {}

	/** True while we are breaking blocks ourselves, so our own breaks don't start another chain. */
	private static boolean breaking = false;

	public static boolean isBreaking() {
		return breaking;
	}

	/**
	 * Breaks each block that is still {@code expected}, stopping when the tool runs low.
	 * Drops (and XP) are moved to {@code collectAt}.
	 */
	public static void breakAll(ServerLevel level, ServerPlayer player, List<BlockPos> blocks,
			Predicate<BlockState> expected,
			TagKey<Item> tool, BlockPos collectAt) {
		AABB area = new AABB(collectAt);
		breaking = true;
		try {
			for (BlockPos pos : blocks) {
				if (!canKeepUsing(player.getMainHandItem(), tool)) break;
				if (!expected.test(level.getBlockState(pos))) continue;
				if (player.gameMode.destroyBlock(pos)) {
					area = area.minmax(new AABB(pos));
				}
			}
		} finally {
			breaking = false;
		}
		gatherDrops(level, area.inflate(1.0), collectAt);
	}

	/** Keep going only while the right tool is in hand and it has more than 1 use left (we never break it). */
	public static boolean canKeepUsing(ItemStack stack, TagKey<Item> tool) {
		if (stack.isEmpty() || !stack.is(tool)) return false;
		if (!stack.isDamageableItem()) return true;
		return stack.getMaxDamage() - stack.getDamageValue() > 1;
	}

	/** Moves items and XP that appeared this tick inside {@code area} to the given block. */
	private static void gatherDrops(ServerLevel level, AABB area, BlockPos target) {
		Vec3 spot = Vec3.atBottomCenterOf(target).add(0, 0.25, 0);
		for (Entity e : level.getEntitiesOfClass(Entity.class, area,
				e -> e.tickCount == 0 && (e instanceof ItemEntity || e instanceof ExperienceOrb))) {
			e.setPos(spot.x, spot.y, spot.z);
			e.setDeltaMovement(Vec3.ZERO);
		}
	}
}
