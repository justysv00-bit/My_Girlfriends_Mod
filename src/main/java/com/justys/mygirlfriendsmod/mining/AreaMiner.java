package com.justys.mygirlfriendsmod.mining;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.harvest.BulkBreak;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Hammers and excavators: mine a block and the 8 blocks around it come out too, in a 3x3
 * square 1 block deep, facing the side you hit. Sneak to mine just one block.
 *
 * <p>Which tools do this is the item tag {@code my_girlfriends_mod:mines_3x3}, so a server
 * data pack can add other tools.
 *
 * <p>Runs on the server only. Every extra block is broken with {@code player.gameMode.destroyBlock},
 * the normal break path, so durability (1 per block), Unbreaking, Fortune, Silk Touch, hunger,
 * stats, XP and land-claim mods all apply per block. Spawn protection is checked here too.
 *
 * <p>Works next to the other harvest features without chaining into them: tree felling and vein
 * mining only run while sneaking (this only runs while not sneaking), line mining skips hammers and
 * excavators, and this skips blocks broken by any of them ({@link BulkBreak#isBreaking()}).
 */
public final class AreaMiner {
	private AreaMiner() {}

	public static final TagKey<Item> MINES_3X3 = TagKey.create(Registries.ITEM, MyGirlfriendsMod.id("mines_3x3"));

	/**
	 * A neighbour is skipped if it's much harder than the block you hit: more than twice as hard, plus 1.
	 * Stone (1.5) still takes ores and deepslate (3), but never obsidian (50).
	 */
	public static final float HARDNESS_FACTOR = 2.0f;
	public static final float HARDNESS_SLACK = 1.0f;

	/** The side of the block each player last started hitting. Server thread only; one entry per player. */
	private static final Map<UUID, Hit> LAST_HIT = new HashMap<>();
	private record Hit(BlockPos pos, Direction face) {}

	/** True while we're breaking the extra blocks, so they don't start another 3x3. */
	private static boolean breaking = false;

	/** True while the extra 8 blocks are being broken, so other harvest features can ignore them. */
	public static boolean isBreaking() {
		return breaking;
	}

	public static void initialize() {
		// The client tells the server which face it hit when it starts mining a block.
		AttackBlockCallback.EVENT.register((player, level, hand, pos, face) -> {
			if (player instanceof ServerPlayer) {
				LAST_HIT.put(player.getUUID(), new Hit(pos.immutable(), face));
			}
			return InteractionResult.PASS;
		});

		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
				onBlockBroken(serverLevel, serverPlayer, pos, state);
			}
		});
	}

	private static void onBlockBroken(ServerLevel level, ServerPlayer player, BlockPos center, BlockState centerState) {
		if (breaking || BulkBreak.isBreaking()) return;
		if (player.isShiftKeyDown() || player.isSpectator()) return;
		ItemStack tool = player.getMainHandItem();
		if (!tool.is(MINES_3X3)) return;
		// Only when the block you hit is one this tool is meant for (a hammer on dirt is just a slow pickaxe).
		if (!tool.isCorrectToolForDrops(centerState)) return;

		float maxHardness = centerState.getDestroySpeed(level, center) * HARDNESS_FACTOR + HARDNESS_SLACK;
		Direction.Axis facing = facingAxis(player, center);

		breaking = true;
		try {
			for (int a = -1; a <= 1; a++) {
				for (int b = -1; b <= 1; b++) {
					if (a == 0 && b == 0) continue;
					if (!canKeepUsing(player)) return;
					BlockPos pos = switch (facing) {
						case X -> center.offset(0, a, b);
						case Y -> center.offset(a, 0, b);
						case Z -> center.offset(a, b, 0);
					};
					if (canMine(level, player, pos, maxHardness)) {
						player.gameMode.destroyBlock(pos);
					}
				}
			}
		} finally {
			breaking = false;
		}
	}

	/** The axis the 3x3 faces: the side you hit, or failing that, the way you're looking. */
	private static Direction.Axis facingAxis(ServerPlayer player, BlockPos center) {
		Hit hit = LAST_HIT.get(player.getUUID());
		if (hit != null && hit.pos().equals(center)) return hit.face().getAxis();
		if (Math.abs(player.getXRot()) > 45.0f) return Direction.Axis.Y;
		return player.getDirection().getAxis();
	}

	private static boolean canMine(ServerLevel level, ServerPlayer player, BlockPos pos, float maxHardness) {
		BlockState state = level.getBlockState(pos);
		if (state.isAir()) return false;
		// Never chests, furnaces, signs or anything else that holds things: break those on purpose.
		if (state.hasBlockEntity()) return false;
		float hardness = state.getDestroySpeed(level, pos);
		if (hardness < 0 || hardness > maxHardness) return false; // bedrock, or much harder than what you hit
		if (!player.getMainHandItem().isCorrectToolForDrops(state)) return false; // torches, wood, wrong tier...
		return level.mayInteract(player, pos); // spawn protection and the world border
	}

	/**
	 * Keep going only while the tool is still in hand and won't break. The block you hit costs
	 * its own 1 durability after this runs, so we stop with 2 left and the tool ends on 1.
	 */
	private static boolean canKeepUsing(ServerPlayer player) {
		ItemStack stack = player.getMainHandItem();
		if (stack.isEmpty() || !stack.is(MINES_3X3)) return false;
		if (player.isCreative() || !stack.isDamageableItem()) return true;
		return stack.getMaxDamage() - stack.getDamageValue() > 2;
	}
}
