package com.justys.mygirlfriendsmod.food;

import com.justys.mygirlfriendsmod.item.BakeryItems;
import com.justys.mygirlfriendsmod.item.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * What you can make by rolling on a kitchen counter with a rolling pin.
 *
 * Put the base on the counter, add any extras (right-click the counter with them),
 * then roll with the rolling pin until it's done. The extras must match exactly.
 */
public final class CounterRecipes {
	private CounterRecipes() {}

	/**
	 * @param base   the item placed on the counter first
	 * @param extras what gets added on top (order doesn't matter)
	 * @param rolls  how many times to use the rolling pin
	 */
	public record Roll(Item base, List<Item> extras, int rolls, Item result, int count) {
		/** True if these extras are exactly the recipe's extras. */
		public boolean matches(Item base, List<Item> added) {
			return this.base == base && sameItems(extras, added);
		}

		/** True if the added extras could still become this recipe (nothing extra, nothing over). */
		public boolean couldBecome(Item base, List<Item> added) {
			if (this.base != base) return false;
			List<Item> left = new ArrayList<>(extras);
			for (Item item : added) {
				if (!left.remove(item)) return false;
			}
			return true;
		}
	}

	private static List<Roll> recipes;

	public static List<Roll> all() {
		if (recipes == null) {
			recipes = List.of(
					new Roll(Items.WHEAT, List.of(), 3, ModItems.FLOUR, 1),
					new Roll(BakeryItems.PASTRY_DOUGH, List.of(), 3, BakeryItems.ROLLED_PASTRY, 1),
					new Roll(ModItems.DOUGH, List.of(BakeryItems.SALT), 4, BakeryItems.BAGUETTE_DOUGH, 1),
					new Roll(ModItems.DOUGH, List.of(BakeryItems.SALT, BakeryItems.SALT), 4, BakeryItems.PRETZEL_DOUGH, 2),
					// Croissants: butter folded into the dough, 3 folds
					new Roll(ModItems.DOUGH, List.of(ModItems.BUTTER, ModItems.BUTTER), 3, BakeryItems.UNBAKED_CROISSANT, 2),
					new Roll(BakeryItems.COOKIE_DOUGH, List.of(Items.SUGAR), 2, BakeryItems.CUT_SUGAR_COOKIES, 4));
		}
		return recipes;
	}

	public static boolean isBase(ItemStack stack) {
		return all().stream().anyMatch(r -> stack.is(r.base()));
	}

	/** Can this item be added on top of what's already on the counter? */
	public static boolean canAdd(Item base, List<Item> added, Item extra) {
		List<Item> next = new ArrayList<>(added);
		next.add(extra);
		return all().stream().anyMatch(r -> r.couldBecome(base, next));
	}

	public static Roll find(Item base, List<Item> added) {
		return all().stream().filter(r -> r.matches(base, added)).findFirst().orElse(null);
	}

	private static boolean sameItems(List<Item> a, List<Item> b) {
		if (a.size() != b.size()) return false;
		List<Item> left = new ArrayList<>(a);
		for (Item item : b) {
			if (!left.remove(item)) return false;
		}
		return true;
	}
}
