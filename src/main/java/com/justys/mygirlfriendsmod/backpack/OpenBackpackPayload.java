package com.justys.mygirlfriendsmod.backpack;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Sent by the client when you press the "Open backpack" key (B by default).
 * It carries no data: the server looks in your own backpack slot, so a modified
 * client can't use it to open anything else.
 */
public record OpenBackpackPayload() implements CustomPacketPayload {
	public static final OpenBackpackPayload INSTANCE = new OpenBackpackPayload();
	public static final CustomPacketPayload.Type<OpenBackpackPayload> TYPE =
			new CustomPacketPayload.Type<>(MyGirlfriendsMod.id("open_backpack"));
	public static final StreamCodec<ByteBuf, OpenBackpackPayload> CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public CustomPacketPayload.Type<OpenBackpackPayload> type() {
		return TYPE;
	}

	/** Registers the packet and what the server does with it. Called from onInitialize(). */
	public static void initialize() {
		PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
		ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			// Only from the normal game view, not while another chest or menu is open.
			if (!player.isAlive() || player.containerMenu != player.inventoryMenu) return;
			ItemStack worn = player.getInventory().getItem(BackpackSlot.INVENTORY_SLOT);
			if (BackpackItem.isBackpack(worn)) {
				BackpackItem.open(player, worn, BackpackSlot.INVENTORY_SLOT);
			}
		});
	}
}
