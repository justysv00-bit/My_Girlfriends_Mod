package com.justys.mygirlfriendsmod.smithing;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Once a second, for every online player:
 * - updates the glow colour of workpieces as they cool
 * - burns anyone holding hot metal without tongs in their other hand
 */
public final class WorkpieceTicker {
    private WorkpieceTicker() {}

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;
            long now = server.overworld().getGameTime();
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                Inventory inventory = player.getInventory();
                for (int i = 0; i < inventory.getContainerSize(); i++) {
                    ItemStack stack = inventory.getItem(i);
                    if (Workpiece.isWorkpiece(stack)) Workpiece.updateGlow(stack, now);
                }
                checkBurn(player, InteractionHand.MAIN_HAND, InteractionHand.OFF_HAND, now);
                checkBurn(player, InteractionHand.OFF_HAND, InteractionHand.MAIN_HAND, now);
            }
        });
    }

    private static void checkBurn(ServerPlayer player, InteractionHand hand, InteractionHand other, long now) {
        ItemStack held = player.getItemInHand(hand);
        if (!Workpiece.isWorkpiece(held) || Workpiece.temperature(held, now) < Workpiece.TOO_HOT_TO_HOLD) return;
        if (player.getItemInHand(other).is(SmithingItems.TONGS) || player.isCreative()) return;
        ServerLevel level = (ServerLevel) player.level();
        player.hurtServer(level, level.damageSources().inFire(), 1.0f);
        player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.forge.burned"));
    }
}