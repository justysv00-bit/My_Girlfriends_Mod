package com.justys.mygirlfriendsmod.farming;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.food.Freshness;
import com.justys.mygirlfriendsmod.food.Perishable;
import com.justys.mygirlfriendsmod.item.ModItems;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;



public final class ModCrops {
    private ModCrops() {}

    // Crop Blocks Creation
    public static final Block TOMATOES = crop("tomatoes", () -> ModCrops.TOMATO_SEEDS);
    public static final Block LETTUCES = crop("lettuce", () -> ModCrops.LETTUCE_SEEDS);
    public static final Block CABBAGES = crop("cabbage", () -> ModCrops.CABBAGE_SEEDS);
    public static final Block BELL_PEPPERS = crop("bell_peppers", () -> ModCrops.BELL_PEPPER_SEEDS);
    public static final Block CORNS = crop("corn", () -> ModCrops.CORN_SEEDS);
    public static final Block CUCUMBERS = crop("cucumber", () -> ModCrops.CUCUMBER_SEEDS);
    public static final Block ONIONS = crop("onions", () -> ModCrops.ONION);
    public static final Block GARLICS = crop("garlics", () -> ModCrops.GARLIC);

    // Seed Items Creation
    public static final Item TOMATO_SEEDS = plantable("tomato_seeds", TOMATOES, new Item.Properties());
    public static final Item LETTUCE_SEEDS = plantable("lettuce_seeds", LETTUCES, new Item.Properties());
    public static final Item CABBAGE_SEEDS = plantable("cabbage_seeds", CABBAGES, new Item.Properties());
    public static final Item BELL_PEPPER_SEEDS = plantable("bell_pepper_seeds", BELL_PEPPERS, new Item.Properties());
    public static final Item CORN_SEEDS = plantable("corn_seeds", CORNS, new Item.Properties());
    public static final Item CUCUMBER_SEEDS = plantable("cucumber_seeds", CUCUMBERS, new Item.Properties());

    //Vegetables
    // Onion and garlic are both food and the thing you plant, exactly like a vanilla carrot.

    public static final Item ONION = plantable("onion", ONIONS, new Item.Properties().food(food(2, 0.3f)));
    public static final Item GARLIC = plantable("garlic", GARLICS, new Item.Properties().food(food(1, 0.2f)));
    public static final Item TOMATO = item("tomato", new Item.Properties().food(food(2, 0.4f)));
    public static final Item LETTUCE = item("lettuce", new Item.Properties().food(food(2, 0.3f)));
    public static final Item CABBAGE = item("cabbage", new Item.Properties().food(food(3, 0.4f)));
    public static final Item BELL_PEPPER = item("bell_pepper", new Item.Properties().food(food(3, 0.4f)));
    public static final Item CORN = item("corn", new Item.Properties().food(food(3, 0.4f)));
    public static final Item CUCUMBER = item("cucumber", new Item.Properties().food(food(2, 0.4f)));

    // -- DISHES -- //
    // Cooking pot (StoveRecipes.java). Served in a bowl, which you get back.
    public static final Item TOMATO_SOUP = bowl("tomato_soup", 7, 0.6f);
    public static final Item FRENCH_ONION_SOUP = bowl("french_onion_soup", 9, 0.8f);
    public static final Item CORN_CHOWDER = bowl("corn_chowder", 9, 0.8f);
    public static final Item GARDEN_VEGETABLE_SOUP = bowl("garden_vegetable_soup", 8, 0.7f);

    // Frying pan (StoveRecipes.java)
    public static final Item POPCORN = item("popcorn", new Item.Properties().food(food(2, 0.2f)));
    public static final Item FRIED_ONIONS = item("fried_onions", new Item.Properties().food(food(3, 0.5f)));
    public static final Item ROASTED_BELL_PEPPER = item("roasted_bell_pepper", new Item.Properties().food(food(5, 0.6f)));

    // Furnace, smoker or campfire (recipe JSON files)
    public static final Item ROASTED_CORN = item("roasted_corn", new Item.Properties().food(food(6, 0.6f)));

    // Crafting table (recipe JSON files)
    public static final Item GARDEN_SALAD = bowl("garden_salad", 6, 0.6f);
    public static final Item COLESLAW = bowl("coleslaw", 5, 0.6f);
    public static final Item GARLIC_BREAD = item("garlic_bread", new Item.Properties().food(food(7, 0.7f)));
    public static final Item PICKLE = item("pickle", new Item.Properties().food(food(3, 0.4f)));


    // List of all plantable crops, for convenience
    public static final List<Item> PLANTABLES = List.of(TOMATO_SEEDS, LETTUCE_SEEDS, CABBAGE_SEEDS, BELL_PEPPER_SEEDS, CORN_SEEDS, CUCUMBER_SEEDS, ONION, GARLIC);

    public static final List<Item> VEGETABLES = List.of(TOMATO, LETTUCE, CABBAGE, BELL_PEPPER, CORN, CUCUMBER);

    public static final List<Item> DISHES = List.of(TOMATO_SOUP, FRENCH_ONION_SOUP, CORN_CHOWDER, GARDEN_VEGETABLE_SOUP, POPCORN, FRIED_ONIONS, ROASTED_BELL_PEPPER, ROASTED_CORN, GARDEN_SALAD, COLESLAW, GARLIC_BREAD, PICKLE);



    /**
     * Called from Freshness.initialize(). Raw vegetables keep, like vanilla carrots and potatoes,
     * but cooked dishes go off. Pickles never spoil: that's what pickling is for.
     * Numbers: days at room temperature, days in the icebox, days in the cupboard, what it turns into.
     */
    public static void registerFreshness() {
        for (Item soup : List.of(TOMATO_SOUP, FRENCH_ONION_SOUP, CORN_CHOWDER, GARDEN_VEGETABLE_SOUP)) {
            Freshness.register(soup, new Perishable(2, 8, 2, ModItems.MOLDY_FOOD));
        }
        Freshness.register(GARDEN_SALAD, new Perishable(1, 4, 1, ModItems.MOLDY_FOOD));
        Freshness.register(COLESLAW, new Perishable(1, 4, 1, ModItems.MOLDY_FOOD));
        Freshness.register(GARLIC_BREAD, new Perishable(3, 2, 5, ModItems.MOLDY_FOOD));
        Freshness.register(PICKLE, new Perishable(30, 30, 30, ModItems.MOLDY_FOOD));
        Freshness.register(ROASTED_CORN, new Perishable(2, 8, 2, ModItems.MOLDY_FOOD));
        Freshness.register(ROASTED_BELL_PEPPER, new Perishable(2, 8, 2, ModItems.MOLDY_FOOD));
        Freshness.register(FRIED_ONIONS, new Perishable(2, 8, 2, ModItems.MOLDY_FOOD));
        Freshness.register(POPCORN, new Perishable(2, 8, 2, ModItems.MOLDY_FOOD));
    }

    // Registration helpers
    private static Block crop(String name, Supplier<? extends ItemLike> seed){
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, MyGirlfriendsMod.id(name));
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT).setId(key);
        return Registry.register(BuiltInRegistries.BLOCK, key, new VegetableCropBlock(seed, properties));
    }

    private static Item plantable(String name, Block crop, Item.Properties settings){
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, MyGirlfriendsMod.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, new BlockItem(crop, settings.useItemDescriptionPrefix().setId(key)));
    }

    private static Item item(String name, Item.Properties settings){
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, MyGirlfriendsMod.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(settings.setId(key)));
    }

    // Food in a bowl; doesn't stack, and gives the bowl back when eaten. This is a helper for registering food items that are served in bowls.
    private static Item bowl(String name, int nutrition, float saturation){
        return item(name, new Item.Properties().stacksTo(1).usingConvertsTo(Items.BOWL).food(food(nutrition, saturation)));
    }

    private static FoodProperties food (int nutrition, float saturation){
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
    }

    public static void initialize() {
        MyGirlfriendsMod.LOGGER.info("Registered {} vegetable crops", PLANTABLES.size());
    }
}
