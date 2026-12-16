package com.justys.mygirlfriendsmod.smithing;

import net.minecraft.ChatFormatting;

/**
 * A heat band is a smithing item that can be applied to a tool or weapon to make it more effective.
 * It is a simple class that does not have any functionality yet, but it is used to identify heat bands
 * in the mod.
 *
 * minTemp is in degrees Celcius. color is the glow (RGB) used to tint the item when it is in the smithing table. The color is also used to tint the tooltip text.
 *
 */

public enum HeatBand {
    // Too cold to work. Hammering it now adds stress
    BLACK (0, 0x5C5C5C, ChatFormatting.DARK_GRAY),
    DULL_RED(550, 0x8B1A0E, ChatFormatting.DARK_RED),
    CHERRY_RED(750, 0xF0761E, ChatFormatting.RED),
    ORANGE(950, 0xF0A01E, ChatFormatting.GOLD),
    YELLOW(1050, 0xFFD23C, ChatFormatting.YELLOW),
    WHITE(1200, 0xFFF6D8, ChatFormatting.WHITE),
    SPARKING(1350, 0xFFFFFF, ChatFormatting.WHITE);

    public final int minTemp;
    public final int color;
    public final ChatFormatting chatColor;

    HeatBand(int minTemp, int color, ChatFormatting chatColor) {
        this.minTemp = minTemp;
        this.color = color;
        this.chatColor = chatColor;

    }

    // The bands temp falls in, e.g. a tool at 800C is in the CHERRY_RED band.
    public static HeatBand of(int temp) {
        HeatBand result = BLACK;
        for (HeatBand band : values()) {
            if (temp >= band.minTemp) result = band;
        }
        return result;
    }

    public String translationKey() {
        return "heat.my_girlfriends_mod." + name().toLowerCase();
    }

}
