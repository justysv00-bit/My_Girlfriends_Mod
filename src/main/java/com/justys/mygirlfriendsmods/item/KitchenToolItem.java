package com.justys.mygirlfriendsmods.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

/**
 * A reusable kitchen tool (mixing bowl, rolling pin).
 *
 * When you use it in a crafting recipe, it isn't used up. It stays in the grid
 * with 1 less durability, and breaks when it runs out, like a worn-out tool.
 *
 * getCraftingRemainder comes from Fabric API's FabricItem interface:
 * it decides what's left in the crafting slot after crafting.
 */
public class KitchenToolItem extends Item {
	public KitchenToolItem(Properties properties) {
		super(properties);
	}

	@Override
	public ItemStackTemplate getCraftingRemainder(ItemStack stack) {
		// Still has durability left: give back a copy with 1 more damage.
		if (stack.getDamageValue() < stack.getMaxDamage() - 1) {
			ItemStack used = stack.copy();
			used.setCount(1);
			used.setDamageValue(stack.getDamageValue() + 1);
			return ItemStackTemplate.fromNonEmptyStack(used);
		}
		// Last use: the tool breaks and nothing is left.
		return null;
	}
}
