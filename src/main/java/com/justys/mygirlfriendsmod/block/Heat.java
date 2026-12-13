package com.justys.mygirlfriendsmod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Is there heat under a pot or pan? A lit stove, campfire or furnace, fire, lava or magma. */
public final class Heat {
	private Heat() {}

	public static boolean isHeated(Level level, BlockPos pos) {
		BlockState below = level.getBlockState(pos.below());
		if (below.hasProperty(BlockStateProperties.LIT)) {
			return below.getValue(BlockStateProperties.LIT);
		}
		return below.is(Blocks.FIRE) || below.is(Blocks.SOUL_FIRE) || below.is(Blocks.LAVA) || below.is(Blocks.MAGMA_BLOCK);
	}
}
