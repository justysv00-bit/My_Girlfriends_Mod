package com.justys.mygirlfriendsmod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A thin wooden board you place on a counter.
 * For now it's decoration. In 0.3.0 it becomes the station for chopping, slicing and
 * cutting cookie shapes (see docs/BAKING_AND_COOKING.md, section 4.1).
 */
public class CuttingBoardBlock extends FacingBlock {
	/** 12 x 1 x 12 pixels, centred on the block. Square, so it doesn't need rotating. */
	private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 1, 14);

	public CuttingBoardBlock(Properties properties) {
		super(properties);
	}

	// The board's outline and hitbox. (No @Override on purpose, so it compiles
	// even if this method's name changes between Minecraft versions.)
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}
}
