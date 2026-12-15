package com.justys.mygirlfriendsmod.client;

import com.justys.mygirlfriendsmod.smithing.HeatBand;
import com.justys.mygirlfriendsmod.smithing.Workpiece;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Tooltip lines for hot metal: its heat colour, roughly how hot, and whether it has been burnt. */
public final class HeatTooltip {
    private HeatTooltip() {}

    public static void initialize() {
        ItemTooltipCallback.EVENT.register((stack, context, type, tooltip) -> {
            if (!Workpiece.isWorkpiece(stack)) return;
            long now = Minecraft.getInstance().level != null ? Minecraft.getInstance().level.getGameTime() : 0;
            int temp = Workpiece.temperature(stack, now);
            HeatBand band = HeatBand.of(temp);
            tooltip.add(Component.translatable("tooltip.my_girlfriends_mod.heat",
                    Component.translatable(band.translationKey()).withStyle(band.chatColor),
                    // Smiths judged heat by eye, so only show it to the nearest 50 degrees.
                    Math.round(temp / 50f) * 50).withStyle(ChatFormatting.GRAY));
            if (temp >= Workpiece.TOO_HOT_TO_HOLD) {
                tooltip.add(Component.translatable("tooltip.my_girlfriends_mod.heat.use_tongs").withStyle(ChatFormatting.RED));
            }
            int burn = Workpiece.burn(stack);
            if (burn > 0) {
                tooltip.add(Component.translatable("tooltip.my_girlfriends_mod.heat.burnt", burn).withStyle(ChatFormatting.DARK_RED));
            }
        });
    }
}