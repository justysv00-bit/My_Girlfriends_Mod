package com.justys.mygirlfriendsmod.food;

import net.minecraft.world.item.Item;

/**
 * How long one kind of food lasts, and what it turns into.
 * All times are in Minecraft days (1 day = 24,000 ticks = 20 real minutes).
 *
 * @param roomDays     lasts this long in your inventory, a chest or on a counter
 * @param iceboxDays   lasts this long in a cold icebox
 * @param cupboardDays lasts this long in a cupboard
 * @param spoilsInto   the item it becomes when it spoils
 */
public record Perishable(double roomDays, double iceboxDays, double cupboardDays, Item spoilsInto) {
	public static final long DAY = 24000;

	public long shelfLifeTicks() {
		return (long) (roomDays * DAY);
	}

	/** How fast it ages in the icebox compared to room temperature (0.25 = 4x slower). */
	public double iceboxRate() {
		return roomDays / iceboxDays;
	}

	public double cupboardRate() {
		return roomDays / cupboardDays;
	}
}
