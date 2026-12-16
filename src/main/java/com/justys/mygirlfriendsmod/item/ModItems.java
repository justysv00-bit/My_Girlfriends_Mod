package com.justys.mygirlfriendsmod.item;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.backpack.BackpackItem;
import com.justys.mygirlfriendsmod.backpack.BackpackTier;
import com.justys.mygirlfriendsmod.gun.GunSounds;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

/**
 * Every item in the mod is created and registered here.
 *
 * A "static final" field runs once, when Java first loads this class.
 * That's why MyGirlfriendsMod calls initialize(): it forces the class to load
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

	// ---------- Spoiled food (0.3.0) ----------
	// What food turns into when it goes off. See food/Freshness.java.

	/** Eating spoiled food: 80% chance of Hunger for 30 seconds, like rotten flesh. */
	public static final Consumable SPOILED_FOOD_EFFECT = Consumables.defaultFood()
			.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 30 * 20, 0), 0.8f))
			.build();
	public static final FoodProperties SPOILED_FOOD = new FoodProperties.Builder()
			.nutrition(2)
			.saturationModifier(0.1f)
			.build();

	public static final Item SPOILED_MILK_BUCKET = register("spoiled_milk_bucket", SpoiledMilkBucketItem::new,
			new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET));
	public static final Item ROTTEN_EGG = register("rotten_egg", Item::new, new Item.Properties().stacksTo(16));
	public static final Item RANCID_BUTTER = register("rancid_butter", Item::new, new Item.Properties());
	public static final Item SPOILED_BATTER = register("spoiled_batter", Item::new, new Item.Properties());
	public static final Item MOLDY_FOOD = register("moldy_food", Item::new,
			new Item.Properties().food(SPOILED_FOOD, SPOILED_FOOD_EFFECT));

	// ---------- Backpacks ----------
	// Extra inventory you carry around. Each tier has one more row (18 -> 54 slots),
	// and you upgrade by crafting your current backpack with better materials.
	// The items inside come along. See backpack/BackpackItem.java and docs/RECIPES.md.

	public static final Item LEATHER_BACKPACK = registerBackpack("leather_backpack", BackpackTier.LEATHER, new Item.Properties());
	public static final Item IRON_BACKPACK = registerBackpack("iron_backpack", BackpackTier.IRON, new Item.Properties());
	public static final Item GOLD_BACKPACK = registerBackpack("gold_backpack", BackpackTier.GOLD, new Item.Properties());
	public static final Item DIAMOND_BACKPACK = registerBackpack("diamond_backpack", BackpackTier.DIAMOND, new Item.Properties());
	/** Like netherite gear, it doesn't burn up in lava or fire. */
	public static final Item NETHERITE_BACKPACK = registerBackpack("netherite_backpack", BackpackTier.NETHERITE,
			new Item.Properties().fireResistant());

	/** Backpacks don't stack, and start with an empty "container" component like a shulker box. */
	private static Item registerBackpack(String name, BackpackTier tier, Item.Properties settings) {
		return register(name, props -> new BackpackItem(tier, props),
				settings.stacksTo(1).component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
	}
	/** What you get if you leave food in the oven far too long. */
	public static final Item BURNT_LUMP = register("burnt_lump", Item::new, new Item.Properties());
	// ---------- Firearms (0.4.0) ----------
	// each gun says which first person viewmodel it uses (assets/.../viewmodels/<name>.json)
	// i animate those in blender, look in tools/viewmodel/ and client/viewmodel/

	// the numbers are: shots it holds, shots per reload, pellets, damage per pellet (2 = 1 heart), spread in degrees, range in blocks, smoke
	// then the gunshot sound and its pitch (lower = deeper)
	// then how many ticks the shot comes after the trigger pull (the flintlocks hammer has to drop first)
	// and last how much the bullet can punch through (1 block of planks takes 2, dirt 0.75, stone always stops it)
	// damage: a player has 20 health and a headshot does double (gun/GunShooting), so the pistol and
	// musket are 1 shot in the head and 2 in the chest. the shotguns do that with all their pellets
	// together up close, less the further away u are cause the pellets spread out
	// the ranges are about what the real ones can hit stuff at, 1 block = 1 meter: a flintlock pistol
	// is a close up gun, a musket reaches way out, a blunderbuss is only good across a room, and a
	// shotgun is in the middle. past half the range the bullets start hitting softer
	public static final Item FLINTLOCK_PISTOL = register("flintlock_pistol",
			p -> new GunItem(p, "flintlock_pistol", new GunItem.Stats(1, 1, 1, 12F, 1.2F, 35, 12, GunSounds.PISTOL_FIRE, 0.9F, 3, 2.4F)), new Item.Properties().stacksTo(1));
	public static final Item MUSKET = register("musket",
			p -> new GunItem(p, "musket", new GunItem.Stats(1, 1, 1, 19F, 0.3F, 120, 16, GunSounds.RIFLE_FIRE, 0.85F, 3, 4.2F)), new Item.Properties().stacksTo(1));
	public static final Item BLUNDERBUSS = register("blunderbuss",
			p -> new GunItem(p, "blunderbuss", new GunItem.Stats(1, 1, 10, 1.8F, 8F, 18, 22, GunSounds.SHOTGUN_FIRE, 0.75F, 3, 1.2F)), new Item.Properties().stacksTo(1));
	public static final Item LEVER_SHOTGUN = register("lever_shotgun",
			p -> new GunItem(p, "lever_shotgun", new GunItem.Stats(5, 1, 8, 2.3F, 5F, 40, 9, GunSounds.SHOTGUN_FIRE, 1.0F, 0, 1.0F)), new Item.Properties().stacksTo(1));
	// the grenade launcher (a flintlock hand mortar): 1 grenade at a time, it lobs it in an arc and it blows up
	// where it lands. the numbers that are 0 arent used for it, look in item/GrenadeLauncherItem
	public static final Item GRENADE_LAUNCHER = register("grenade_launcher",
			p -> new GrenadeLauncherItem(p, "grenade_launcher", new GunItem.Stats(1, 1, 0, 0F, 1.5F, 0, 16, GunSounds.SHOTGUN_FIRE, 0.6F, 3, 0F)), new Item.Properties().stacksTo(1));
	// what the grenade looks like flying thru the air. its not ammo, u dont need any to reload
	public static final Item GRENADE = register("grenade", Item::new, new Item.Properties());

	// Mu$hin disclaimer (for the guns part above)
	// I made this mod with my friend if you do not own the mod do not steal the assets and animations

	// ---------- Registration helper ----------

	/**
	 * Creates an item and adds it to Minecraft's item registry.
	 *
	 * @param name     the item's ID path, e.g. "flour" becomes my_girlfriends_mod:flour
	 * @param factory  how to build the item (Item::new for plain items, or a custom class)
	 * @param settings properties like durability, stack size or food
	 */
	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties settings) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, MyGirlfriendsMod.id(name));
		Item item = factory.apply(settings.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	/** Called from onInitialize() so this class loads and the fields above get registered. */
	public static void initialize() {
		MyGirlfriendsMod.LOGGER.info("Registered baking items");
	}
}
