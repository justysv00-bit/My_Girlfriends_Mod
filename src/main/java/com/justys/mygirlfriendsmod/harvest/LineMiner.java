package com.justys.mygirlfriendsmod.harvest;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.mining.AreaMiner;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Line mining: press the "Toggle line mining" key (Left Ctrl by default) to turn it on or off.
 * While it's on, every block you mine with a pickaxe, shovel, axe or hoe also mines the blocks
 * straight behind it that the same tool is meant for, in the direction you're looking.
 * Better tools dig a longer line.
 *
 * <p>The on/off state lives on the server (the key just sends a "toggle" packet), and every
 * block is broken with {@link BulkBreak}, the normal break path, so it's multiplayer-safe.
 */
public final class LineMiner {
	private LineMiner() {}

	/** Extra blocks mined behind the first one, by tool tier (index = {@link MiningTool#tier}). */
	private static final int[] LENGTHS = {0, 1, 2, 3, 4, 6, 8};

	/** Players who have line mining turned on. Cleared when they log out. */
	private static final Set<UUID> ENABLED = new HashSet<>();

	/** Sent by the client when the toggle key is pressed. Carries no data. */
	public record TogglePayload() implements CustomPacketPayload {
		public static final TogglePayload INSTANCE = new TogglePayload();
		public static final CustomPacketPayload.Type<TogglePayload> TYPE =
				new CustomPacketPayload.Type<>(MyGirlfriendsMod.id("toggle_line_mining"));
		public static final StreamCodec<ByteBuf, TogglePayload> CODEC = StreamCodec.unit(INSTANCE);

		@Override
		public CustomPacketPayload.Type<TogglePayload> type() {
			return TYPE;
		}
	}

	public static void initialize() {
		PayloadTypeRegistry.serverboundPlay().register(TogglePayload.TYPE, TogglePayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(TogglePayload.TYPE, (payload, context) -> toggle(context.player()));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ENABLED.remove(handler.player.getUUID()));

		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
				onBlockBroken(serverLevel, serverPlayer, pos, state);
			}
		});
	}

	public static int lengthFor(ItemStack tool) {
		return LENGTHS[MiningTool.tier(tool)];
	}

	private static void toggle(ServerPlayer player) {
		UUID id = player.getUUID();
		if (ENABLED.remove(id)) {
			player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.line_mining.off")
					.withStyle(ChatFormatting.GRAY));
		} else {
			ENABLED.add(id);
			ItemStack held = player.getMainHandItem();
			MutableComponent text = MiningTool.of(held) != null
					? Component.translatable("message.my_girlfriends_mod.line_mining.on_length", lengthFor(held) + 1)
					: Component.translatable("message.my_girlfriends_mod.line_mining.on");
			player.sendOverlayMessage(text.withStyle(ChatFormatting.GOLD));
		}
	}

	private static void onBlockBroken(ServerLevel level, ServerPlayer player, BlockPos origin, BlockState state) {
		if (BulkBreak.isBreaking() || AreaMiner.isBreaking()) return;
		if (!ENABLED.contains(player.getUUID())) return;
		if (player.isCreative() || player.isSpectator()) return;
		// Shift is for vein mining and tree felling, so line mining stays out of their way.
		if (player.isShiftKeyDown()) return;
		ItemStack held = player.getMainHandItem();
		// Hammers and excavators already dig 3x3 (mining/AreaMiner.java), so they don't line mine too.
		if (held.is(AreaMiner.MINES_3X3)) return;
		MiningTool tool = MiningTool.of(held);
		if (tool == null || !BulkBreak.canKeepUsing(held, tool.items)) return;
		if (!canLineMine(level, origin, state, player, tool)) return;

		// Straight ahead: the way you're looking (up and down count too).
		Direction ahead = player.getNearestViewDirection();
		List<BlockPos> line = new ArrayList<>();
		BlockPos next = origin;
		for (int i = 0; i < lengthFor(held); i++) {
			next = next.relative(ahead);
			// Stop at the first air gap, liquid, or block this tool isn't meant for.
			if (!canLineMine(level, next, level.getBlockState(next), player, tool)) break;
			line.add(next);
		}
		if (line.isEmpty()) return;

		BulkBreak.breakAll(level, player, line, tool::isFor, tool.items, origin);
	}

	/** Blocks this tool is meant for and can harvest. Never unbreakable blocks like bedrock. */
	private static boolean canLineMine(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player, MiningTool tool) {
		return tool.isFor(state)
				&& state.getDestroySpeed(level, pos) >= 0
				&& player.hasCorrectToolForDrops(state);
	}
}
