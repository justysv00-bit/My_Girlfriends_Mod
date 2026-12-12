package com.justys.mygirlfriendsmod.harvest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The four mining tools, each paired with the blocks it's meant for (vanilla's "mineable" tags).
 * Used by vein mining and line mining so every tool works the same way.
 */
public enum MiningTool {
	PICKAXE(ItemTags.PICKAXES, BlockTags.MINEABLE_WITH_PICKAXE),
	SHOVEL(ItemTags.SHOVELS, BlockTags.MINEABLE_WITH_SHOVEL),
	AXE(ItemTags.AXES, BlockTags.MINEABLE_WITH_AXE),
	HOE(ItemTags.HOES, BlockTags.MINEABLE_WITH_HOE);

	public final TagKey<Item> items;
	public final TagKey<Block> blocks;

	MiningTool(TagKey<Item> items, TagKey<Block> blocks) {
		this.items = items;
		this.blocks = blocks;
	}

	/** Which mining tool this is, or null for a hand, sword, or anything else. */
	public static MiningTool of(ItemStack stack) {
		if (stack.isEmpty()) return null;
		for (MiningTool tool : values()) {
			if (stack.is(tool.items)) return tool;
		}
		return null;
	}

	/** True if this tool is meant for the block (e.g. a shovel on gravel). */
	public boolean isFor(BlockState state) {
		return state.is(blocks);
	}

	/**
	 * How strong the tool is, from its name: wooden 1, stone 2, copper/golden 3, iron 4,
	 * diamond 5, netherite 6. Tools from other mods count as 2.
	 */
	public static int tier(ItemStack stack) {
		String name = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
		if (name.startsWith("wooden_")) return 1;
		if (name.startsWith("stone_")) return 2;
		if (name.startsWith("copper_") || name.startsWith("golden_")) return 3;
		if (name.startsWith("iron_")) return 4;
		if (name.startsWith("diamond_")) return 5;
		if (name.startsWith("netherite_")) return 6;
		return 2;
	}
}
