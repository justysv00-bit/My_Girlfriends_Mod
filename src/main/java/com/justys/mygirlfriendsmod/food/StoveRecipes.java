package com.justys.mygirlfriendsmod.food;

import com.justys.mygirlfriendsmod.item.BakeryItems;
import com.justys.mygirlfriendsmod.item.KitchenItems;
import com.justys.mygirlfriendsmod.item.ModItems;
import com.justys.mygirlfriendsmod.farming.ModCrops;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** What the cooking pot and frying pan can make. */
public final class StoveRecipes {
	private StoveRecipes() {}

	/** Pot: fill with water, add exactly these ingredients, heat for 20 seconds. Serve with bowls. */
	public record Pot(List<Item> ingredients, Item result, int servings) {}

	/** Pan: one item in, fried for `ticks`, `count` out. Leave it 2.5x as long and it burns. */
	public record Pan(Item input, Item result, int count, int ticks) {}

	public static final int POT_TICKS = 400;

	private static List<Pot> pots;
	private static List<Pan> pans;

	public static List<Pot> pots() {
		if (pots == null) {
			pots = List.of(
					new Pot(List.of(Items.CARROT, Items.POTATO, Items.BEETROOT, BakeryItems.SALT), KitchenItems.VEGETABLE_STEW, 3),
					new Pot(List.of(Items.BEEF, Items.CARROT, Items.POTATO, BakeryItems.SALT), KitchenItems.BEEF_STEW, 3),
					new Pot(List.of(Items.CHICKEN, Items.CARROT, BakeryItems.SALT), KitchenItems.CHICKEN_SOUP, 3),
					new Pot(List.of(Items.COD, Items.POTATO, BakeryItems.CREAM), KitchenItems.FISH_CHOWDER, 3),
					new Pot(List.of(Items.SALMON, Items.POTATO, BakeryItems.CREAM), KitchenItems.FISH_CHOWDER, 3),
					new Pot(List.of(Items.PUMPKIN, BakeryItems.CREAM, BakeryItems.SALT), KitchenItems.PUMPKIN_SOUP, 3),
					new Pot(List.of(Items.BROWN_MUSHROOM, Items.RED_MUSHROOM, BakeryItems.CREAM), KitchenItems.CREAMY_MUSHROOM_SOUP, 3),
					// Vegetable garden
					new Pot(List.of(ModCrops.TOMATO, ModCrops.TOMATO, BakeryItems.SALT), ModCrops.TOMATO_SOUP, 3),
					new Pot(List.of(ModCrops.ONION, ModCrops.ONION, Items.BREAD, ModItems.BUTTER), ModCrops.FRENCH_ONION_SOUP, 3),
					new Pot(List.of(ModCrops.CORN, Items.POTATO, BakeryItems.CREAM), ModCrops.CORN_CHOWDER, 3),
					new Pot(List.of(ModCrops.TOMATO, ModCrops.ONION, ModCrops.CABBAGE, BakeryItems.SALT), ModCrops.GARDEN_VEGETABLE_SOUP, 3));
		}
		return pots;
	}

	public static List<Pan> pans() {
		if (pans == null) {
			pans = List.of(
					new Pan(Items.EGG, KitchenItems.FRIED_EGG, 1, 160),
					new Pan(Items.BROWN_EGG, KitchenItems.FRIED_EGG, 1, 160),
					new Pan(Items.BLUE_EGG, KitchenItems.FRIED_EGG, 1, 160),
					new Pan(Items.POTATO, KitchenItems.HASH_BROWNS, 1, 200),
					new Pan(Items.PORKCHOP, KitchenItems.BACON, 3, 200),
					new Pan(ModItems.CUPCAKE_BATTER, KitchenItems.PANCAKES, 3, 200),
					new Pan(Items.BEEF, Items.COOKED_BEEF, 1, 240),
					new Pan(Items.CHICKEN, Items.COOKED_CHICKEN, 1, 240),
					new Pan(Items.COD, Items.COOKED_COD, 1, 200),
					new Pan(Items.SALMON, Items.COOKED_SALMON, 1, 200),
					new Pan(Items.MUTTON, Items.COOKED_MUTTON, 1, 240),
					new Pan(Items.RABBIT, Items.COOKED_RABBIT, 1, 240),
					// Vegetable garden
					new Pan(ModCrops.CORN, ModCrops.POPCORN, 3, 160),
					new Pan(ModCrops.ONION, ModCrops.FRIED_ONIONS, 1, 160),
					new Pan(ModCrops.BELL_PEPPER, ModCrops.ROASTED_BELL_PEPPER, 1, 200));
		}
		return pans;
	}

	public static Pan pan(ItemStack stack) {
		for (Pan pan : pans()) if (stack.is(pan.input())) return pan;
		return null;
	}

	public static Pot pot(List<Item> added) {
		for (Pot pot : pots()) if (sameItems(pot.ingredients(), added)) return pot;
		return null;
	}

	/** Could adding this item still lead to some pot recipe? */
	public static boolean canAddToPot(List<Item> added, Item extra) {
		List<Item> next = new ArrayList<>(added);
		next.add(extra);
		for (Pot pot : pots()) {
			List<Item> left = new ArrayList<>(pot.ingredients());
			boolean ok = true;
			for (Item item : next) {
				if (!left.remove(item)) { ok = false; break; }
			}
			if (ok) return true;
		}
		return false;
	}

	private static boolean sameItems(List<Item> a, List<Item> b) {
		if (a.size() != b.size()) return false;
		List<Item> left = new ArrayList<>(a);
		for (Item item : b) if (!left.remove(item)) return false;
		return true;
	}
}
