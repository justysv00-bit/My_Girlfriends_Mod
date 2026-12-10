package com.justys.mygirlfriendsmods.item;

import com.justys.mygirlfriendsmods.MyGirlfriendsMods;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

/**
 * Every item in the mod is created and registered here.
 *
 * A "static final" field runs once, when Java first loads this class.
 * That's why MyGirlfriendsMods calls initialize(): it forces the class to load
 * during mod startup, which registers everything below.
 */
public final class ModItems {
	private ModItems() {}

	// ---------- Baking ingredients (0.1.0) ----------

	public static final Item FLOUR = register("flour", Item::new, new Item.Properties());
	public static final Item BUTTER = register("butter", Item::new, new Item.Properties());
	public static final Item DOUGH = register("dough", Item::new, new Item.Properties());
	public static final Item CUPCAKE_BATTER = register("cupcake_batter", Item::new, new Item.Properties());

	// ---------- Baking tools (0.1.0) ----------
	// Durability = how many crafts they survive. KitchenToolItem makes them
	// stay in the crafting grid and lose 1 durability each time.

	public static final Item MIXING_BOWL = register("mixing_bowl", KitchenToolItem::new,
			new Item.Properties().durability(64));
	public static final Item ROLLING_PIN = register("rolling_pin", KitchenToolItem::new,
			new Item.Properties().durability(64));

	// ---------- Baked goods (0.1.0) ----------

	/** Same hunger as bread (5), a bit more saturation because it's a treat. */
	public static final FoodProperties VANILLA_CUPCAKE_FOOD = new FoodProperties.Builder()
			.nutrition(5)
			.saturationModifier(0.7f)
			.build();

	public static final Item VANILLA_CUPCAKE = register("vanilla_cupcake", Item::new,
			new Item.Properties().food(VANILLA_CUPCAKE_FOOD));

	// ---------- Registration helper ----------

	/**
	 * Creates an item and adds it to Minecraft's item registry.
	 *
	 * @param name     the item's ID path, e.g. "flour" becomes my_girlfriends_mods:flour
	 * @param factory  how to build the item (Item::new for plain items, or a custom class)
	 * @param settings properties like durability, stack size or food
	 */
	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties settings) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, MyGirlfriendsMods.id(name));
		Item item = factory.apply(settings.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	/** Called from onInitialize() so this class loads and the fields above get registered. */
	public static void initialize() {
		MyGirlfriendsMods.LOGGER.info("Registered baking items");
	}
}
