package com.justys.mygirlfriendsmod.food;

import com.justys.mygirlfriendsmod.item.BakeryItems;
import com.justys.mygirlfriendsmod.item.KitchenItems;
import com.justys.mygirlfriendsmod.item.ModItems;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * What the oven can bake, at which dial setting, and for how long.
 *
 * Times use the mod's clock: 1 real-world recipe minute = 1 in-game minute = 16.7 ticks.
 * So a cupcake's real 20 minutes is 333 ticks, about 17 seconds.
 */
public final class BakingRecipes {
	private BakingRecipes() {}

	/**
	 * @param ticks        how long it takes at the right temperature to reach "Perfect" (100%)
	 * @param perfectScale how long the Perfect window lasts compared to normal (0.5 = half as long, e.g. macarons)
	 */
	public record Bake(Item input, Item result, OvenTemperature temperature, int ticks, float perfectScale) {}

	private static final Map<Item, Bake> BY_INPUT = new HashMap<>();
	private static final Map<Item, Bake> BY_RESULT = new HashMap<>();

	public static void initialize() {
		add(new Bake(ModItems.CUPCAKE_BATTER, ModItems.VANILLA_CUPCAKE, OvenTemperature.MEDIUM, minutes(20), 1f));
		BakeryItems.registerBakes();
		KitchenItems.registerBakes();
		add(new Bake(ModItems.DOUGH, Items.BREAD, OvenTemperature.HIGH, minutes(25), 1f));
	}

	public static void add(Bake bake) {
		BY_INPUT.put(bake.input(), bake);
		BY_RESULT.put(bake.result(), bake);
	}

	public static int minutes(int realMinutes) {
		return Math.round(realMinutes * 1000f / 60f);
	}

	/** The recipe that starts from this raw item, or null. */
	public static Bake forInput(Item item) {
		return BY_INPUT.get(item);
	}

	/** The recipe that produces this baked item, or null. */
	public static Bake forResult(Item item) {
		return BY_RESULT.get(item);
	}
}
