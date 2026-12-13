package com.justys.mygirlfriendsmod.item;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.food.BakingRecipes;
import com.justys.mygirlfriendsmod.food.Freshness;
import com.justys.mygirlfriendsmod.food.OvenTemperature;
import com.justys.mygirlfriendsmod.food.Perishable;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Kitchen extras (0.3.0): sourdough, stews from the cooking pot, and food from the frying pan. */
public final class KitchenItems {
	private KitchenItems() {}

	// ---------- Sourdough ----------

	public static final Item SOURDOUGH_STARTER = register("sourdough_starter",
			p -> new SourdoughStarterItem(false, p), new Item.Properties().stacksTo(1));
	public static final Item DORMANT_SOURDOUGH_STARTER = register("dormant_sourdough_starter",
			p -> new SourdoughStarterItem(true, p), new Item.Properties().stacksTo(1));
	public static final Item SOURDOUGH_DOUGH = register("sourdough_dough", Item::new, new Item.Properties());
	public static final Item SOURDOUGH_LOAF = register("sourdough_loaf", Item::new, new Item.Properties().food(food(7, 0.8f)));

	// ---------- Cooking pot (stews and soups, served in a bowl) ----------

	public static final Item VEGETABLE_STEW = stew("vegetable_stew", 8, 0.7f);
	public static final Item BEEF_STEW = stew("beef_stew", 10, 0.8f);
	public static final Item CHICKEN_SOUP = stew("chicken_soup", 8, 0.8f);
	public static final Item FISH_CHOWDER = stew("fish_chowder", 9, 0.8f);
	public static final Item PUMPKIN_SOUP = stew("pumpkin_soup", 7, 0.7f);
	public static final Item CREAMY_MUSHROOM_SOUP = stew("creamy_mushroom_soup", 8, 0.7f);

	// ---------- Frying pan ----------

	public static final Item FRIED_EGG = register("fried_egg", Item::new, new Item.Properties().food(food(3, 0.6f)));
	public static final Item HASH_BROWNS = register("hash_browns", Item::new, new Item.Properties().food(food(5, 0.6f)));
	public static final Item BACON = register("bacon", Item::new, new Item.Properties().food(food(3, 0.8f)));
	public static final Item PANCAKES = register("pancakes", Item::new, new Item.Properties().food(food(4, 0.6f)));

	public static final List<Item> ALL = List.of(SOURDOUGH_STARTER, DORMANT_SOURDOUGH_STARTER, SOURDOUGH_DOUGH, SOURDOUGH_LOAF,
			VEGETABLE_STEW, BEEF_STEW, CHICKEN_SOUP, FISH_CHOWDER, PUMPKIN_SOUP, CREAMY_MUSHROOM_SOUP,
			FRIED_EGG, HASH_BROWNS, BACON, PANCAKES);

	public static void registerBakes() {
		BakingRecipes.add(new BakingRecipes.Bake(SOURDOUGH_DOUGH, SOURDOUGH_LOAF, OvenTemperature.HIGH, BakingRecipes.minutes(45), 1f));
	}

	public static void registerFreshness() {
		// The starter "goes hungry": unfed for 3 days (12 in the icebox) it goes dormant.
		Freshness.register(SOURDOUGH_STARTER, new Perishable(3, 12, 3, DORMANT_SOURDOUGH_STARTER));
		Freshness.register(SOURDOUGH_DOUGH, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		// Bread goes stale faster in a fridge, so sourdough keeps better in the cupboard.
		Freshness.register(SOURDOUGH_LOAF, new Perishable(5, 3, 7, ModItems.MOLDY_FOOD));
		for (Item stew : List.of(VEGETABLE_STEW, BEEF_STEW, CHICKEN_SOUP, FISH_CHOWDER, PUMPKIN_SOUP, CREAMY_MUSHROOM_SOUP)) {
			Freshness.register(stew, new Perishable(2, 8, 2, ModItems.MOLDY_FOOD));
		}
		Freshness.register(FRIED_EGG, new Perishable(2, 8, 2, ModItems.MOLDY_FOOD));
		Freshness.register(HASH_BROWNS, new Perishable(2, 8, 2, ModItems.MOLDY_FOOD));
		Freshness.register(BACON, new Perishable(4, 16, 4, Items.ROTTEN_FLESH));
		Freshness.register(PANCAKES, new Perishable(2, 6, 3, ModItems.MOLDY_FOOD));
	}

	private static Item stew(String name, int nutrition, float saturation) {
		return register(name, Item::new, new Item.Properties().stacksTo(1).usingConvertsTo(Items.BOWL).food(food(nutrition, saturation)));
	}

	private static FoodProperties food(int nutrition, float saturationModifier) {
		return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturationModifier).build();
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties settings) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, MyGirlfriendsMod.id(name));
		Item item = factory.apply(settings.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	public static void initialize() {
		MyGirlfriendsMod.LOGGER.info("Registered kitchen extras");
	}
}
