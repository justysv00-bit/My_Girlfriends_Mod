package com.justys.mygirlfriendsmod.smithing;

import com.justys.mygirlfriendsmod.component.ModComponents;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

/**
 * Heat maths for a piece of hot metal (a "workpiece").
 *
 * We don't update every item every tick. Instead a workpiece remembers how hot it was (HEAT)
 * and when (HEAT_TIME), and its heat now is worked out from how long it has been cooling.
 * This is the same trick the food code uses for freshness and HOT_UNTIL.
 */

public final class Workpiece {
    private Workpiece() {}

    // Room temp, degrees C.
    public static final int ROOM = 20;
    // Cooling in the air, degrees C per tick. 1 tick = 1/20 second.
    public static final double AIR_COOLING_PER_TICK = 1.5;
    //Above this you cannot hold it in your bare hand: need tongs
    public static final int TOO_HOT_TO_HOLD = 60;

    public static boolean isWorkpiece(ItemStack stack){
        return stack.is(SmithingItems.IRON_WORKPIECE);
    }

// how hot it is right now, in degrees C.
    public static int temperature(ItemStack stack, long now){
        Integer heat = stack.get(ModComponents.HEAT);
        Long since = stack.get(ModComponents.HEAT_TIME);
        if (heat == null || since == null) return ROOM;
        double cooled = heat - AIR_COOLING_PER_TICK * Math.max(0, now - since);
        return (int)Math.max(ROOM, cooled);
    }

    public static HeatBand band (ItemStack stack, long now){
        return HeatBand.of(temperature(stack, now));
    }

    public static void setTemperature(ItemStack stack, int temp, long now){
        stack.set(ModComponents.HEAT, temp);
        stack.set(ModComponents.HEAT_TIME, now);
        updateGlow(stack, now);
    }
    /** Seconds this piece spent "sparking" (burnt). Feeds into quality in phase 3. */
    public static int burn(ItemStack stack){
        return stack.getOrDefault(ModComponents.BURN, 0);
    }

    public static void addBurn(ItemStack stack, int seconds){
        stack.set(ModComponents.BURN, burn(stack) + seconds);
    }

    /**
     * The item model tints the workpiece with colour 0 of its custom model data
     * (see assets/my_girlfriends_mod/items/iron_workpiece.json), so this makes it glow.
     */
    public static void updateGlow(ItemStack stack, long now) {
        int color = band(stack, now).color;
        CustomModelData current = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        if (current != null && current.colors().size() == 1 && current.colors().get(0) == color) return;
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(), List.of(color)));
    }
    /** Turn a cold iron ingot into a workpiece at room temperature. */
    public static ItemStack fromIngot(long now){
        ItemStack piece = new ItemStack(SmithingItems.IRON_WORKPIECE);
        setTemperature(piece, ROOM, now);
        return piece;
    }

}

