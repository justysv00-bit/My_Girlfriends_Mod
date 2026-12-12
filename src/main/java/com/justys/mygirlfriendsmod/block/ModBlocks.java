package com.justys.mygirlfriendsmod.block;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;

/**
 * Every block in the mod is created and registered here, together with
 * the item you hold in your hand to place it (its "block item").
 */
public final class ModBlocks {
	private ModBlocks() {}

	// ---------- Kitchen (0.2.0) ----------

	/** Works like a smoker for now: bakes cupcake batter and cooks food. Glows when lit. */
	public static final Block OVEN = register("oven", OvenBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.METAL)
					.strength(3.5f)
					.requiresCorrectToolForDrops()
					.lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 13 : 0));

	/** A wooden food chest that keeps food cold while it has ice in it. */
	public static final Block ICEBOX = register("icebox", IceboxBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.WOOD)
					.strength(2.5f));

	/** 27-slot kitchen storage. Bread and pastry keep longer in here (0.3.0). */
	public static final Block CUPBOARD = register("cupboard", CupboardBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.WOOD)
					.strength(2.5f));

	/** Kitchen counter with a stone top. Same on every side so rows of counters join up seamlessly. */
	public static final Block COUNTER = register("counter", CounterBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.WOOD)
					.strength(2.5f));

	/** Thin board for chopping and cutting (recipes in 0.3.0). noOcclusion: it doesn't hide the block below. */
	public static final Block CUTTING_BOARD = register("cutting_board", CuttingBoardBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.WOOD)
					.strength(0.5f)
					.noOcclusion());

	/** Hand-cranked butter churn: pour in milk, churn into cream, keep churning for butter. */
	public static final Block BUTTER_CHURN = register("butter_churn", ButterChurnBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.WOOD)
					.strength(1.5f)
					.noOcclusion());

	// ---------- Registration helper ----------

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory,
			BlockBehaviour.Properties properties) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, MyGirlfriendsMod.id(name));
		Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(properties.setId(blockKey)));

		// The block item has the same name, and uses the block's translation ("block.my_girlfriends_mod.oven").
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, MyGirlfriendsMod.id(name));
		Registry.register(BuiltInRegistries.ITEM, itemKey,
				new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey)));

		return block;
	}

	public static void initialize() {
		MyGirlfriendsMod.LOGGER.info("Registered kitchen blocks");
	}
}
