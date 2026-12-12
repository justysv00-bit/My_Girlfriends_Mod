package com.justys.mygirlfriendsmod.item;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.mining.AreaMiner;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

/**
 * Mining tools that dig a 3x3 area: hammers (pickaxe-type) and excavators (shovel-type).
 * The digging itself is in mining/AreaMiner.java. Recipes are in docs/RECIPES.md.
 *
 * Kept apart from ModItems so it doesn't clash with other features being added there.
 */
public final class ModTools {
	private ModTools() {}

	/** Each swing can cost up to 9 durability, so these last 4x as long as a normal tool of the same material. */
	public static final int DURABILITY_MULTIPLIER = 4;
	/** They're heavy: they dig at 60% of the speed of a normal pickaxe or shovel. */
	public static final float SPEED_MULTIPLIER = 0.6f;

	/**
	 * Gold sits between iron and diamond, like the backpacks. Vanilla gold tools are weaker than
	 * stone, so this isn't vanilla gold: it mines what iron can, is faster and tougher than iron,
	 * and keeps gold's high enchantability. Repaired with gold ingots.
	 */
	public static final ToolMaterial GOLD = new ToolMaterial(ToolMaterial.IRON.incorrectBlocksForDrops(),
			(ToolMaterial.IRON.durability() + ToolMaterial.DIAMOND.durability()) / 2, // 905
			7.0f, // iron 6, diamond 8
			2.5f, // iron 2, diamond 3
			ToolMaterial.GOLD.enchantmentValue(),
			ToolMaterial.GOLD.repairItems());

	// ---------- Hammers (3x3, like a pickaxe) ----------

	public static final Item IRON_HAMMER = hammer("iron_hammer", ToolMaterial.IRON, new Item.Properties());
	public static final Item GOLD_HAMMER = hammer("gold_hammer", GOLD, new Item.Properties());
	public static final Item DIAMOND_HAMMER = hammer("diamond_hammer", ToolMaterial.DIAMOND, new Item.Properties());
	/** Like netherite gear, it doesn't burn up in lava or fire. */
	public static final Item NETHERITE_HAMMER = hammer("netherite_hammer", ToolMaterial.NETHERITE,
			new Item.Properties().fireResistant());

	// ---------- Excavators (3x3, like a shovel) ----------

	public static final Item IRON_EXCAVATOR = excavator("iron_excavator", ToolMaterial.IRON, new Item.Properties());
	public static final Item GOLD_EXCAVATOR = excavator("gold_excavator", GOLD, new Item.Properties());
	public static final Item DIAMOND_EXCAVATOR = excavator("diamond_excavator", ToolMaterial.DIAMOND, new Item.Properties());
	public static final Item NETHERITE_EXCAVATOR = excavator("netherite_excavator", ToolMaterial.NETHERITE,
			new Item.Properties().fireResistant());

	/** Same tier as the vanilla material (what it can mine, repair item, enchantability), but tougher and slower. */
	private static ToolMaterial heavy(ToolMaterial base) {
		return new ToolMaterial(base.incorrectBlocksForDrops(),
				base.durability() * DURABILITY_MULTIPLIER,
				base.speed() * SPEED_MULTIPLIER,
				base.attackDamageBonus(),
				base.enchantmentValue(),
				base.repairItems());
	}

	/** A pickaxe with a heavier hit and slower swing (vanilla pickaxe is 1.0 / -2.8). */
	private static Item hammer(String name, ToolMaterial material, Item.Properties settings) {
		return register(name, Item::new, settings.pickaxe(heavy(material), 3.0f, -3.2f));
	}

	/**
	 * A shovel with a heavier hit and slower swing (vanilla is 1.5 / -3.0). Minecraft 26.4 has no
	 * ShovelItem class any more: shovel() adds the component that lets right-click make paths.
	 */
	private static Item excavator(String name, ToolMaterial material, Item.Properties settings) {
		return register(name, Item::new, settings.shovel(heavy(material), 2.5f, -3.2f));
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties settings) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, MyGirlfriendsMod.id(name));
		Item item = factory.apply(settings.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	/** Called from onInitialize(): registers the tools, adds them to the end of our creative tab, and turns on 3x3 mining. */
	public static void initialize() {
		CreativeModeTabEvents.modifyOutputEvent(ModCreativeTabs.MAIN_TAB_KEY).register(output -> {
			output.accept(IRON_HAMMER);
			output.accept(GOLD_HAMMER);
			output.accept(DIAMOND_HAMMER);
			output.accept(NETHERITE_HAMMER);
			output.accept(IRON_EXCAVATOR);
			output.accept(GOLD_EXCAVATOR);
			output.accept(DIAMOND_EXCAVATOR);
			output.accept(NETHERITE_EXCAVATOR);
		});
		AreaMiner.initialize();
		MyGirlfriendsMod.LOGGER.info("Registered hammers and excavators");
	}
}
