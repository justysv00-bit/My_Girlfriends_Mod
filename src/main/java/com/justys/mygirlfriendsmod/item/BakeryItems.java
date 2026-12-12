package com.justys.mygirlfriendsmod.item;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.food.BakingRecipes;
import com.justys.mygirlfriendsmod.food.Freshness;
import com.justys.mygirlfriendsmod.food.OvenTemperature;
import com.justys.mygirlfriendsmod.food.Perishable;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

/**
 * The bakery: ingredients, raw doughs and batters, baked goods and drinks (0.3.0).
 *
 * GENERATED from the catalog in scripts/bakery.py (items, art, recipes, names).
 * To add a new treat, add a line there and re-run it, or copy an existing entry here by hand
 * and add its texture, models, recipe and name like any other item.
 */
public final class BakeryItems {
	private BakeryItems() {}

	public static final Item CURDLED_CREAM = register("curdled_cream", Item::new, new Item.Properties().food(ModItems.SPOILED_FOOD, ModItems.SPOILED_FOOD_EFFECT));
	public static final Item SPOILED_JUICE = register("spoiled_juice", Item::new, new Item.Properties().stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE).food(ModItems.SPOILED_FOOD, spoiledDrink()));
	public static final Item SALT = register("salt", Item::new, new Item.Properties());
	public static final Item CHOCOLATE = register("chocolate", Item::new, new Item.Properties());
	public static final Item CREAM = register("cream", Item::new, new Item.Properties());
	public static final Item CREAM_CHEESE = register("cream_cheese", Item::new, new Item.Properties());
	public static final Item FROSTING = register("frosting", Item::new, new Item.Properties());
	public static final Item SWEET_BERRY_JAM = register("sweet_berry_jam", Item::new, new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE));
	public static final Item PASTRY_DOUGH = register("pastry_dough", Item::new, new Item.Properties());
	public static final Item ROLLED_PASTRY = register("rolled_pastry", Item::new, new Item.Properties());
	public static final Item COOKIE_DOUGH = register("cookie_dough", Item::new, new Item.Properties());
	public static final Item SWEET_DOUGH = register("sweet_dough", Item::new, new Item.Properties());
	public static final Item BAGUETTE_DOUGH = register("baguette_dough", Item::new, new Item.Properties());
	public static final Item BAGUETTE = register("baguette", Item::new, new Item.Properties().food(food(6, 0.6f)));
	public static final Item BRIOCHE_DOUGH = register("brioche_dough", Item::new, new Item.Properties());
	public static final Item BRIOCHE = register("brioche", Item::new, new Item.Properties().food(food(6, 0.8f)));
	public static final Item UNBAKED_CROISSANT = register("unbaked_croissant", Item::new, new Item.Properties());
	public static final Item CROISSANT = register("croissant", Item::new, new Item.Properties().food(food(4, 0.8f)));
	public static final Item UNBAKED_STICKY_BUNS = register("unbaked_sticky_buns", Item::new, new Item.Properties());
	public static final Item HONEY_STICKY_BUN = register("honey_sticky_bun", Item::new, new Item.Properties().food(food(5, 0.7f)));
	public static final Item PRETZEL_DOUGH = register("pretzel_dough", Item::new, new Item.Properties());
	public static final Item SOFT_PRETZEL = register("soft_pretzel", Item::new, new Item.Properties().food(food(4, 0.5f)));
	public static final Item DINNER_ROLL_DOUGH = register("dinner_roll_dough", Item::new, new Item.Properties());
	public static final Item DINNER_ROLL = register("dinner_roll", Item::new, new Item.Properties().food(food(3, 0.5f)));
	public static final Item PUMPKIN_BREAD_BATTER = register("pumpkin_bread_batter", Item::new, new Item.Properties());
	public static final Item PUMPKIN_BREAD = register("pumpkin_bread", Item::new, new Item.Properties().food(food(7, 0.7f)));
	public static final Item HARDTACK_DOUGH = register("hardtack_dough", Item::new, new Item.Properties());
	public static final Item HARDTACK = register("hardtack", Item::new, new Item.Properties().food(food(3, 0.3f)));
	public static final Item CUT_SUGAR_COOKIES = register("cut_sugar_cookies", Item::new, new Item.Properties());
	public static final Item SUGAR_COOKIE = register("sugar_cookie", Item::new, new Item.Properties().food(food(2, 0.4f)));
	public static final Item CHOCOLATE_CHIP_COOKIE_DOUGH = register("chocolate_chip_cookie_dough", Item::new, new Item.Properties());
	public static final Item CHOCOLATE_CHIP_COOKIE = register("chocolate_chip_cookie", Item::new, new Item.Properties().food(food(2, 0.5f)));
	public static final Item SHORTBREAD_DOUGH = register("shortbread_dough", Item::new, new Item.Properties());
	public static final Item SHORTBREAD = register("shortbread", Item::new, new Item.Properties().food(food(2, 0.4f)));
	public static final Item THUMBPRINT_COOKIE_DOUGH = register("thumbprint_cookie_dough", Item::new, new Item.Properties());
	public static final Item JAM_THUMBPRINT_COOKIE = register("jam_thumbprint_cookie", Item::new, new Item.Properties().food(food(2, 0.5f)));
	public static final Item HONEY_COOKIE_DOUGH = register("honey_cookie_dough", Item::new, new Item.Properties());
	public static final Item HONEY_COOKIE = register("honey_cookie", Item::new, new Item.Properties().food(food(2, 0.5f)));
	public static final Item MACARON_BATTER = register("macaron_batter", Item::new, new Item.Properties());
	public static final Item MACARON = register("macaron", Item::new, new Item.Properties().food(food(2, 0.6f)));
	public static final Item CHOCOLATE_CUPCAKE_BATTER = register("chocolate_cupcake_batter", Item::new, new Item.Properties());
	public static final Item CHOCOLATE_CUPCAKE = register("chocolate_cupcake", Item::new, new Item.Properties().food(food(5, 0.7f)));
	public static final Item SWEET_BERRY_MUFFIN_BATTER = register("sweet_berry_muffin_batter", Item::new, new Item.Properties());
	public static final Item SWEET_BERRY_MUFFIN = register("sweet_berry_muffin", Item::new, new Item.Properties().food(food(5, 0.7f)));
	public static final Item BROWNIE_BATTER = register("brownie_batter", Item::new, new Item.Properties());
	public static final Item FUDGE_BROWNIE = register("fudge_brownie", Item::new, new Item.Properties().food(food(4, 0.7f)));
	public static final Item CARROT_CAKE_BATTER = register("carrot_cake_batter", Item::new, new Item.Properties());
	public static final Item CARROT_CAKE = register("carrot_cake", Item::new, new Item.Properties().food(food(8, 0.8f)));
	public static final Item UNBAKED_CHEESECAKE = register("unbaked_cheesecake", Item::new, new Item.Properties());
	public static final Item CHEESECAKE = register("cheesecake", Item::new, new Item.Properties().food(food(8, 0.9f)));
	public static final Item CHOUX_PASTRY = register("choux_pastry", Item::new, new Item.Properties());
	public static final Item CREAM_PUFF = register("cream_puff", Item::new, new Item.Properties().food(food(3, 0.6f)));
	public static final Item SCONE_DOUGH = register("scone_dough", Item::new, new Item.Properties());
	public static final Item SCONE = register("scone", Item::new, new Item.Properties().food(food(3, 0.5f)));
	public static final Item UNBAKED_GLOW_BERRY_TART = register("unbaked_glow_berry_tart", Item::new, new Item.Properties());
	public static final Item GLOW_BERRY_TART = register("glow_berry_tart", Item::new, new Item.Properties().food(food(5, 0.8f), eat(MobEffects.NIGHT_VISION, 60 * 20)));
	public static final Item UNBAKED_APPLE_PIE = register("unbaked_apple_pie", Item::new, new Item.Properties());
	public static final Item APPLE_PIE = register("apple_pie", Item::new, new Item.Properties().food(food(8, 0.7f)));
	public static final Item UNBAKED_SWEET_BERRY_PIE = register("unbaked_sweet_berry_pie", Item::new, new Item.Properties());
	public static final Item SWEET_BERRY_PIE = register("sweet_berry_pie", Item::new, new Item.Properties().food(food(8, 0.7f)));
	public static final Item UNBAKED_HONEY_CUSTARD_PIE = register("unbaked_honey_custard_pie", Item::new, new Item.Properties());
	public static final Item HONEY_CUSTARD_PIE = register("honey_custard_pie", Item::new, new Item.Properties().food(food(8, 0.8f)));
	public static final Item UNBAKED_CHOCOLATE_CREAM_PIE = register("unbaked_chocolate_cream_pie", Item::new, new Item.Properties());
	public static final Item CHOCOLATE_CREAM_PIE = register("chocolate_cream_pie", Item::new, new Item.Properties().food(food(8, 0.8f)));
	public static final Item SCONE_WITH_JAM_AND_CREAM = register("scone_with_jam_and_cream", Item::new, new Item.Properties().food(food(6, 0.9f)));
	public static final Item FROSTED_CUPCAKE = register("frosted_cupcake", Item::new, new Item.Properties().food(food(6, 0.8f)));
	public static final Item HOT_COCOA = register("hot_cocoa", Item::new, new Item.Properties().stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE).food(drinkFood(3, 0.6f), drink(MobEffects.REGENERATION, 5 * 20)));
	public static final Item APPLE_JUICE = register("apple_juice", Item::new, new Item.Properties().stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE).food(drinkFood(3, 0.4f), drink((Object) null)));
	public static final Item SWEET_BERRY_JUICE = register("sweet_berry_juice", Item::new, new Item.Properties().stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE).food(drinkFood(2, 0.3f), drink((Object) null)));
	public static final Item GLOW_BERRY_FIZZ = register("glow_berry_fizz", Item::new, new Item.Properties().stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE).food(drinkFood(2, 0.3f), drink(MobEffects.NIGHT_VISION, 90 * 20)));
	public static final Item MELON_JUICE = register("melon_juice", Item::new, new Item.Properties().stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE).food(drinkFood(2, 0.4f), drink((Object) null)));
	public static final Item CARROT_JUICE = register("carrot_juice", Item::new, new Item.Properties().stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE).food(drinkFood(3, 0.5f), drink((Object) null)));
	public static final Item HONEY_MILK = register("honey_milk", Item::new, new Item.Properties().stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE).food(drinkFood(4, 0.5f), drink(MobEffects.REGENERATION, 3 * 20)));
	public static final Item PUMPKIN_SPICE_LATTE = register("pumpkin_spice_latte", Item::new, new Item.Properties().stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE).food(drinkFood(4, 0.5f), drink(MobEffects.SPEED, 60 * 20)));

	/** Creative tab order: ingredients. */
	public static final List<Item> INGREDIENTS = List.of(SALT, CHOCOLATE, CREAM, CREAM_CHEESE, FROSTING, SWEET_BERRY_JAM, PASTRY_DOUGH, ROLLED_PASTRY, COOKIE_DOUGH, SWEET_DOUGH);
	/** Creative tab order: breads. */
	public static final List<Item> BREADS = List.of(BAGUETTE, BRIOCHE, CROISSANT, HONEY_STICKY_BUN, SOFT_PRETZEL, DINNER_ROLL, PUMPKIN_BREAD, HARDTACK);
	/** Creative tab order: cookies. */
	public static final List<Item> COOKIES = List.of(SUGAR_COOKIE, CHOCOLATE_CHIP_COOKIE, SHORTBREAD, JAM_THUMBPRINT_COOKIE, HONEY_COOKIE, MACARON);
	/** Creative tab order: desserts. */
	public static final List<Item> DESSERTS = List.of(CHOCOLATE_CUPCAKE, SWEET_BERRY_MUFFIN, FUDGE_BROWNIE, CARROT_CAKE, CHEESECAKE, CREAM_PUFF, SCONE, GLOW_BERRY_TART, SCONE_WITH_JAM_AND_CREAM, FROSTED_CUPCAKE);
	/** Creative tab order: pies. */
	public static final List<Item> PIES = List.of(APPLE_PIE, SWEET_BERRY_PIE, HONEY_CUSTARD_PIE, CHOCOLATE_CREAM_PIE);
	/** Creative tab order: drinks. */
	public static final List<Item> DRINKS = List.of(HOT_COCOA, APPLE_JUICE, SWEET_BERRY_JUICE, GLOW_BERRY_FIZZ, MELON_JUICE, CARROT_JUICE, HONEY_MILK, PUMPKIN_SPICE_LATTE);
	/** Creative tab order: raw. */
	public static final List<Item> RAW = List.of(BAGUETTE_DOUGH, BRIOCHE_DOUGH, UNBAKED_CROISSANT, UNBAKED_STICKY_BUNS, PRETZEL_DOUGH, DINNER_ROLL_DOUGH, PUMPKIN_BREAD_BATTER, HARDTACK_DOUGH, CUT_SUGAR_COOKIES, CHOCOLATE_CHIP_COOKIE_DOUGH, SHORTBREAD_DOUGH, THUMBPRINT_COOKIE_DOUGH, HONEY_COOKIE_DOUGH, MACARON_BATTER, CHOCOLATE_CUPCAKE_BATTER, SWEET_BERRY_MUFFIN_BATTER, BROWNIE_BATTER, CARROT_CAKE_BATTER, UNBAKED_CHEESECAKE, CHOUX_PASTRY, SCONE_DOUGH, UNBAKED_GLOW_BERRY_TART, UNBAKED_APPLE_PIE, UNBAKED_SWEET_BERRY_PIE, UNBAKED_HONEY_CUSTARD_PIE, UNBAKED_CHOCOLATE_CREAM_PIE);
	/** Creative tab order: spoiled. */
	public static final List<Item> SPOILED = List.of(CURDLED_CREAM, SPOILED_JUICE);

	/** Oven recipes: raw item -> baked item, dial setting, real minutes, Perfect window size. */
	public static void registerBakes() {
		BakingRecipes.add(new BakingRecipes.Bake(BAGUETTE_DOUGH, BAGUETTE, OvenTemperature.HIGH, BakingRecipes.minutes(25), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(BRIOCHE_DOUGH, BRIOCHE, OvenTemperature.MEDIUM, BakingRecipes.minutes(30), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(UNBAKED_CROISSANT, CROISSANT, OvenTemperature.HIGH, BakingRecipes.minutes(18), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(UNBAKED_STICKY_BUNS, HONEY_STICKY_BUN, OvenTemperature.MEDIUM, BakingRecipes.minutes(25), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(PRETZEL_DOUGH, SOFT_PRETZEL, OvenTemperature.HIGH, BakingRecipes.minutes(12), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(DINNER_ROLL_DOUGH, DINNER_ROLL, OvenTemperature.MEDIUM, BakingRecipes.minutes(15), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(PUMPKIN_BREAD_BATTER, PUMPKIN_BREAD, OvenTemperature.MEDIUM, BakingRecipes.minutes(60), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(HARDTACK_DOUGH, HARDTACK, OvenTemperature.LOW, BakingRecipes.minutes(60), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(CUT_SUGAR_COOKIES, SUGAR_COOKIE, OvenTemperature.MEDIUM, BakingRecipes.minutes(10), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(CHOCOLATE_CHIP_COOKIE_DOUGH, CHOCOLATE_CHIP_COOKIE, OvenTemperature.MEDIUM, BakingRecipes.minutes(11), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(SHORTBREAD_DOUGH, SHORTBREAD, OvenTemperature.LOW, BakingRecipes.minutes(20), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(THUMBPRINT_COOKIE_DOUGH, JAM_THUMBPRINT_COOKIE, OvenTemperature.MEDIUM, BakingRecipes.minutes(12), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(HONEY_COOKIE_DOUGH, HONEY_COOKIE, OvenTemperature.MEDIUM, BakingRecipes.minutes(10), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(MACARON_BATTER, MACARON, OvenTemperature.LOW, BakingRecipes.minutes(15), 0.5f));
		BakingRecipes.add(new BakingRecipes.Bake(CHOCOLATE_CUPCAKE_BATTER, CHOCOLATE_CUPCAKE, OvenTemperature.MEDIUM, BakingRecipes.minutes(20), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(SWEET_BERRY_MUFFIN_BATTER, SWEET_BERRY_MUFFIN, OvenTemperature.MEDIUM, BakingRecipes.minutes(22), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(BROWNIE_BATTER, FUDGE_BROWNIE, OvenTemperature.MEDIUM, BakingRecipes.minutes(25), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(CARROT_CAKE_BATTER, CARROT_CAKE, OvenTemperature.MEDIUM, BakingRecipes.minutes(35), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(UNBAKED_CHEESECAKE, CHEESECAKE, OvenTemperature.LOW, BakingRecipes.minutes(60), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(CHOUX_PASTRY, CREAM_PUFF, OvenTemperature.HIGH, BakingRecipes.minutes(30), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(SCONE_DOUGH, SCONE, OvenTemperature.HIGH, BakingRecipes.minutes(15), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(UNBAKED_GLOW_BERRY_TART, GLOW_BERRY_TART, OvenTemperature.MEDIUM, BakingRecipes.minutes(25), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(UNBAKED_APPLE_PIE, APPLE_PIE, OvenTemperature.HIGH, BakingRecipes.minutes(50), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(UNBAKED_SWEET_BERRY_PIE, SWEET_BERRY_PIE, OvenTemperature.MEDIUM, BakingRecipes.minutes(45), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(UNBAKED_HONEY_CUSTARD_PIE, HONEY_CUSTARD_PIE, OvenTemperature.MEDIUM, BakingRecipes.minutes(40), 1.0f));
		BakingRecipes.add(new BakingRecipes.Bake(UNBAKED_CHOCOLATE_CREAM_PIE, CHOCOLATE_CREAM_PIE, OvenTemperature.MEDIUM, BakingRecipes.minutes(35), 1.0f));
	}

	/** Shelf life in Minecraft days: room / icebox / cupboard, and what it spoils into. */
	public static void registerFreshness() {
		Freshness.register(CREAM, new Perishable(2, 8, 2, CURDLED_CREAM));
		Freshness.register(CREAM_CHEESE, new Perishable(4, 16, 4, CURDLED_CREAM));
		Freshness.register(FROSTING, new Perishable(3, 12, 3, CURDLED_CREAM));
		Freshness.register(ROLLED_PASTRY, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(PASTRY_DOUGH, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(COOKIE_DOUGH, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(SWEET_DOUGH, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(BAGUETTE_DOUGH, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(BAGUETTE, new Perishable(2, 1, 3, ModItems.MOLDY_FOOD));
		Freshness.register(BRIOCHE_DOUGH, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(BRIOCHE, new Perishable(3, 5, 4, ModItems.MOLDY_FOOD));
		Freshness.register(UNBAKED_CROISSANT, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(CROISSANT, new Perishable(2, 4, 3, ModItems.MOLDY_FOOD));
		Freshness.register(UNBAKED_STICKY_BUNS, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(HONEY_STICKY_BUN, new Perishable(3, 5, 4, ModItems.MOLDY_FOOD));
		Freshness.register(PRETZEL_DOUGH, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(SOFT_PRETZEL, new Perishable(2, 3, 3, ModItems.MOLDY_FOOD));
		Freshness.register(DINNER_ROLL_DOUGH, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(DINNER_ROLL, new Perishable(3, 5, 4, ModItems.MOLDY_FOOD));
		Freshness.register(PUMPKIN_BREAD_BATTER, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(PUMPKIN_BREAD, new Perishable(4, 7, 5, ModItems.MOLDY_FOOD));
		Freshness.register(HARDTACK_DOUGH, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(CUT_SUGAR_COOKIES, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(SUGAR_COOKIE, new Perishable(7, 10, 10, ModItems.MOLDY_FOOD));
		Freshness.register(CHOCOLATE_CHIP_COOKIE_DOUGH, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(CHOCOLATE_CHIP_COOKIE, new Perishable(5, 8, 8, ModItems.MOLDY_FOOD));
		Freshness.register(SHORTBREAD_DOUGH, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(SHORTBREAD, new Perishable(14, 20, 20, ModItems.MOLDY_FOOD));
		Freshness.register(THUMBPRINT_COOKIE_DOUGH, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(JAM_THUMBPRINT_COOKIE, new Perishable(5, 8, 8, ModItems.MOLDY_FOOD));
		Freshness.register(HONEY_COOKIE_DOUGH, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(HONEY_COOKIE, new Perishable(7, 10, 10, ModItems.MOLDY_FOOD));
		Freshness.register(MACARON_BATTER, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(MACARON, new Perishable(3, 7, 5, ModItems.MOLDY_FOOD));
		Freshness.register(CHOCOLATE_CUPCAKE_BATTER, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(CHOCOLATE_CUPCAKE, new Perishable(3, 6, 6, ModItems.MOLDY_FOOD));
		Freshness.register(SWEET_BERRY_MUFFIN_BATTER, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(SWEET_BERRY_MUFFIN, new Perishable(3, 5, 5, ModItems.MOLDY_FOOD));
		Freshness.register(BROWNIE_BATTER, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(FUDGE_BROWNIE, new Perishable(4, 7, 6, ModItems.MOLDY_FOOD));
		Freshness.register(CARROT_CAKE_BATTER, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(CARROT_CAKE, new Perishable(2, 6, 4, ModItems.MOLDY_FOOD));
		Freshness.register(UNBAKED_CHEESECAKE, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(CHEESECAKE, new Perishable(1, 5, 2, ModItems.MOLDY_FOOD));
		Freshness.register(CHOUX_PASTRY, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(CREAM_PUFF, new Perishable(1, 3, 2, ModItems.MOLDY_FOOD));
		Freshness.register(SCONE_DOUGH, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(SCONE, new Perishable(2, 3, 3, ModItems.MOLDY_FOOD));
		Freshness.register(UNBAKED_GLOW_BERRY_TART, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(GLOW_BERRY_TART, new Perishable(1, 4, 2, ModItems.MOLDY_FOOD));
		Freshness.register(UNBAKED_APPLE_PIE, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(APPLE_PIE, new Perishable(2, 5, 3, ModItems.MOLDY_FOOD));
		Freshness.register(UNBAKED_SWEET_BERRY_PIE, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(SWEET_BERRY_PIE, new Perishable(2, 5, 3, ModItems.MOLDY_FOOD));
		Freshness.register(UNBAKED_HONEY_CUSTARD_PIE, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(HONEY_CUSTARD_PIE, new Perishable(2, 5, 3, ModItems.MOLDY_FOOD));
		Freshness.register(UNBAKED_CHOCOLATE_CREAM_PIE, new Perishable(2, 8, 2, ModItems.SPOILED_BATTER));
		Freshness.register(CHOCOLATE_CREAM_PIE, new Perishable(1, 5, 2, ModItems.MOLDY_FOOD));
		Freshness.register(SCONE_WITH_JAM_AND_CREAM, new Perishable(1, 3, 2, ModItems.MOLDY_FOOD));
		Freshness.register(FROSTED_CUPCAKE, new Perishable(3, 6, 6, ModItems.MOLDY_FOOD));
		Freshness.register(HOT_COCOA, new Perishable(2, 8, 2, SPOILED_JUICE));
		Freshness.register(APPLE_JUICE, new Perishable(3, 9, 3, SPOILED_JUICE));
		Freshness.register(SWEET_BERRY_JUICE, new Perishable(3, 9, 3, SPOILED_JUICE));
		Freshness.register(GLOW_BERRY_FIZZ, new Perishable(3, 9, 3, SPOILED_JUICE));
		Freshness.register(MELON_JUICE, new Perishable(3, 9, 3, SPOILED_JUICE));
		Freshness.register(CARROT_JUICE, new Perishable(3, 9, 3, SPOILED_JUICE));
		Freshness.register(HONEY_MILK, new Perishable(2, 8, 2, SPOILED_JUICE));
		Freshness.register(PUMPKIN_SPICE_LATTE, new Perishable(2, 8, 2, SPOILED_JUICE));
	}

	// ---------- Helpers ----------

	private static FoodProperties food(int nutrition, float saturationModifier) {
		return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturationModifier).build();
	}

	/** Drinks can be drunk even when you're not hungry. */
	private static FoodProperties drinkFood(int nutrition, float saturationModifier) {
		return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturationModifier).alwaysEdible().build();
	}

	/** Eating gives this effect (always). */
	private static Consumable eat(Holder<MobEffect> effect, int ticks) {
		return Consumables.defaultFood()
				.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(effect, ticks, 0), 1f))
				.build();
	}

	/** Drinking sound and animation, plus an optional effect. */
	private static Consumable drink(Holder<MobEffect> effect, int ticks) {
		return Consumables.defaultDrink()
				.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(effect, ticks, 0), 1f))
				.build();
	}

	private static Consumable drink(Object none) {
		return Consumables.defaultDrink().build();
	}

	/** Spoiled juice: drinking it makes you queasy. */
	private static Consumable spoiledDrink() {
		return Consumables.defaultDrink()
				.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NAUSEA, 10 * 20, 0), 0.8f))
				.build();
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties settings) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, MyGirlfriendsMod.id(name));
		Item item = factory.apply(settings.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	public static void initialize() {
		MyGirlfriendsMod.LOGGER.info("Registered {} bakery items", INGREDIENTS.size() + BREADS.size() + COOKIES.size()
				+ DESSERTS.size() + PIES.size() + DRINKS.size() + RAW.size() + SPOILED.size());
	}
}
