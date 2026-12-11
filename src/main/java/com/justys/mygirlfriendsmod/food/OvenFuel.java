package com.justys.mygirlfriendsmod.food;

import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * How long things burn in the oven, in ticks (20 ticks = 1 second).
 * Same numbers as a vanilla furnace. Anything else a furnace accepts burns for 15 seconds.
 */
public final class OvenFuel {
	private OvenFuel() {}

	public static int burnTicks(ItemStack stack) {
		if (stack.isEmpty()) return 0;
		if (stack.is(Items.LAVA_BUCKET)) return 20000;
		if (stack.is(Items.COAL_BLOCK)) return 16000;
		if (stack.is(Items.DRIED_KELP_BLOCK)) return 4000;
		if (stack.is(Items.BLAZE_ROD)) return 2400;
		if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) return 1600;
		if (stack.is(ItemTags.LOGS_THAT_BURN) || stack.is(ItemTags.PLANKS)) return 300;
		if (stack.is(Items.STICK)) return 100;
		if (stack.has(DataComponents.COOKING_FUEL)) return 300;
		return 0;
	}

	public static boolean isFuel(ItemStack stack) {
		return burnTicks(stack) > 0;
	}
}
