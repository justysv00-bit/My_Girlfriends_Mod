package com.justys.mygirlfriendsmod.harvest;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Line mining: press the "Toggle line mining" key (Left Ctrl by default) to turn it on or off.
 * While it's on, every block you mine with a pickaxe also mines the blocks straight behind it,
 * in the direction you're looking. Better pickaxes dig a longer line.
 *
 * <p>The on/off state lives on the server (the key just sends a "toggle" packet), and every
 * block is broken with {@link BulkBreak}, the normal break path, so it's multiplayer-safe.
 */
public final class LineMiner {
	private LineMiner() {}

	/** Extra blocks mined behind the first one, per pickaxe. Pickaxes from other mods get {@link #DEFAULT_LENGTH}. */
	private static final Map<Item, Integer> LENGTHS = Map.of(
			Items.WOODEN_PICKAXE, 1,
			Items.STONE_PICKAXE, 2,
			Items.COPPER_PICKAXE, 3,
			Items.GOLDEN_PICKAXE, 3,
			Items.IRON_PICKAXE, 4,
			Items.DIAMOND_PICKAXE, 6,
			Items.NETHERITE_PICKAXE, 8);
	public static final int DEFAULT_LENGTH = 2;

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

	public static int lengthFor(ItemStack pickaxe) {
		return LENGTHS.getOrDefault(pickaxe.getItem(), DEFAULT_LENGTH);
	}

	private static void toggle(ServerPlayer player) {
		UUID id = player.getUUID();
		if (ENABLED.remove(id)) {
			player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.line_mining.off")
					.withStyle(ChatFormatting.GRAY));
		} else {
			ENABLED.add(id);
			ItemStack held = player.getMainHandItem();
			MutableComponent text = held.is(ItemTags.PICKAXES)
					? Component.translatable("message.my_girlfriends_mod.line_mining.on_length", lengthFor(held) + 1)
					: Component.translatable("message.my_girlfriends_mod.line_mining.on");
			player.sendOverlayMessage(text.withStyle(ChatFormatting.GOLD));
		}
	}

	private static void onBlockBroken(ServerLevel level, ServerPlayer player, BlockPos origin, BlockState state) {
		if (BulkBreak.isBreaking()) return;
		if (!ENABLED.contains(player.getUUID())) return;
		if (player.isCreative() || player.isSpectator()) return;
		// Shift is for vein mining, so line mining stays out of its way.
		if (player.isShiftKeyDown()) return;
		ItemStack pickaxe = player.getMainHandItem();
		if (!BulkBreak.canKeepUsing(pickaxe, ItemTags.PICKAXES)) return;
		if (!canLineMine(level, origin, state, player)) return;

		// Straight ahead: the way you're looking (up and down count too).
		Direction ahead = player.getNearestViewDirection();
		List<BlockPos> line = new ArrayList<>();
		BlockPos next = origin;
		for (int i = 0; i < lengthFor(pickaxe); i++) {
			next = next.relative(ahead);
			// Stop at the first air gap, liquid, or block a pickaxe can't mine.
			if (!canLineMine(level, next, level.getBlockState(next), player)) break;
			line.add(next);
		}
		if (line.isEmpty()) return;

		BulkBreak.breakAll(level, player, line, s -> s.is(BlockTags.MINEABLE_WITH_PICKAXE), ItemTags.PICKAXES, origin);
	}

	/** Pickaxe blocks this pickaxe can actually harvest. Never unbreakable blocks like bedrock. */
	private static boolean canLineMine(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player) {
		return state.is(BlockTags.MINEABLE_WITH_PICKAXE)
				&& state.getDestroySpeed(level, pos) >= 0
				&& player.hasCorrectToolForDrops(state);
	}
}
