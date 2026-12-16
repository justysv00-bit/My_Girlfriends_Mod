package com.justys.mygirlfriendsmod.food;

import com.justys.mygirlfriendsmod.component.ModComponents;
import com.justys.mygirlfriendsmod.item.BakeryItems;
import com.justys.mygirlfriendsmod.item.KitchenItems;
import com.justys.mygirlfriendsmod.item.ModItems;
import com.justys.mygirlfriendsmod.farming.ModCrops;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The spoilage rules: which foods spoil, how fast, and into what.
 * See docs/BAKING_AND_COOKING.md, section 6.
 *
 * Nothing here ticks per item. A food stack just remembers when it was made
 * (the FRESHNESS component), and we compare that with the current time.
 */
public final class Freshness {
	private Freshness() {}

	private static final Map<Item, Perishable> TABLE = new HashMap<>();

	/** Fills the table. Called once at startup, after our items exist. */
	public static void initialize() {
		Item rot = Items.ROTTEN_FLESH;

		// Raw meat and fish: 2 days, 8 in the icebox.
		for (Item raw : new Item[] {Items.BEEF, Items.PORKCHOP, Items.CHICKEN, Items.MUTTON, Items.RABBIT, Items.COD, Items.SALMON}) {
			TABLE.put(raw, new Perishable(2, 8, 2, rot));
		}
		// Cooked meat and fish: 4 days, 16 in the icebox.
		for (Item cooked : new Item[] {Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.COOKED_CHICKEN, Items.COOKED_MUTTON,
				Items.COOKED_RABBIT, Items.COOKED_COD, Items.COOKED_SALMON}) {
			TABLE.put(cooked, new Perishable(4, 16, 4, rot));
		}

		// Dairy and eggs get their own rotten versions.
		TABLE.put(Items.MILK_BUCKET, new Perishable(2, 8, 2, ModItems.SPOILED_MILK_BUCKET));
		for (Item egg : new Item[] {Items.EGG, Items.BROWN_EGG, Items.BLUE_EGG}) {
			TABLE.put(egg, new Perishable(7, 28, 7, ModItems.ROTTEN_EGG));
		}
		TABLE.put(ModItems.BUTTER, new Perishable(5, 20, 5, ModItems.RANCID_BUTTER));

		// Raw dough and batter contain egg and milk, so they need the icebox too.
		TABLE.put(ModItems.DOUGH, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		TABLE.put(ModItems.CUPCAKE_BATTER, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));

		// Baked goods go moldy. Cupcakes: 3 days, 6 in the icebox or cupboard.
		TABLE.put(ModItems.VANILLA_CUPCAKE, new Perishable(3, 6, 6, ModItems.MOLDY_FOOD));

		// Everything from the bakery (breads, cookies, desserts, pies, drinks, doughs)
		BakeryItems.registerFreshness();
		KitchenItems.registerFreshness();
		ModCrops.registerFreshness();
	}

	/** Adds a food to the spoilage table (used by BakeryItems). */
	public static void register(Item item, Perishable perishable) {
		TABLE.put(item, perishable);
	}

	public static Perishable get(ItemStack stack) {
		return stack.isEmpty() ? null : TABLE.get(stack.getItem());
	}

	public static boolean isPerishable(ItemStack stack) {
		return get(stack) != null;
	}

	/** Rounded to the in-game hour, so food made around the same time still stacks together. */
	public static long stampTime(long now) {
		return (now / 1000) * 1000;
	}

	/** How much of its shelf life is left, from 1.0 (fresh) to 0.0 (spoiled). -1 if it doesn't spoil. */
	public static double fractionLeft(ItemStack stack, long now) {
		Perishable p = get(stack);
		Long made = stack.get(ModComponents.FRESHNESS);
		if (p == null || made == null) return -1;
		double left = 1.0 - (double) (now - made) / p.shelfLifeTicks();
		return Math.max(0.0, Math.min(1.0, left));
	}

	/**
	 * Checks every slot of a container: stamps new food with the current time,
	 * and swaps spoiled food for its rotten version.
	 */
	public static void update(Container container, long now) {
		for (int slot = 0; slot < container.getContainerSize(); slot++) {
			ItemStack stack = container.getItem(slot);
			if (stack.isEmpty()) continue;

			// Dough starts rising; hot food that has cooled loses its "Hot" tag so it stacks again.
			if (Proofing.stamp(stack, now)) {
				container.setChanged();
			}
			Long hot = stack.get(ModComponents.HOT_UNTIL);
			if (hot != null && now >= hot) {
				stack.remove(ModComponents.HOT_UNTIL);
				container.setChanged();
			}

			Perishable p = get(stack);
			if (p == null) continue;

			Long made = stack.get(ModComponents.FRESHNESS);
			if (made == null) {
				stack.set(ModComponents.FRESHNESS, stampTime(now));
				container.setChanged();
			} else if (now - made >= p.shelfLifeTicks()) {
				container.setItem(slot, new ItemStack(p.spoilsInto(), stack.getCount()));
			}
		}
	}

	/**
	 * Food sitting in storage ages at a different speed. We move its "made" time so that,
	 * over the last `elapsed` ticks, it only aged elapsed * rate.
	 * rate 0.25 = aged 4x slower (icebox), rate 1.5 = aged faster (bread in the icebox).
	 */
	public static void age(ItemStack stack, long elapsed, double rate) {
		Long made = stack.get(ModComponents.FRESHNESS);
		if (made == null || elapsed <= 0 || rate == 1.0) return;
		stack.set(ModComponents.FRESHNESS, made + (long) (elapsed * (1.0 - rate)));
	}
}
