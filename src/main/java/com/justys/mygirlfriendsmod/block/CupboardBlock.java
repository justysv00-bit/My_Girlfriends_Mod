package com.justys.mygirlfriendsmod.block;

import com.justys.mygirlfriendsmod.block.entity.CupboardBlockEntity;
import com.justys.mygirlfriendsmod.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A 27-slot kitchen cupboard. In 0.3.0, bread and pastry last twice as long in here
 * (see docs/BAKING_AND_COOKING.md, section 6.2).
 */
public class CupboardBlock extends FacingBlock implements EntityBlock {
	public CupboardBlock(Properties properties) {
		super(properties);
	}

	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CupboardBlockEntity(pos, state);
	}

	/** Server only: lets the cupboard age the food inside at cupboard speed. */
	@Override
	@SuppressWarnings("unchecked")
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (!(level instanceof ServerLevel) || type != ModBlockEntities.CUPBOARD) return null;
		return (BlockEntityTicker<T>) (BlockEntityTicker<CupboardBlockEntity>) (l, pos, s, cupboard) -> cupboard.serverTick((ServerLevel) l);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (level instanceof ServerLevel && level.getBlockEntity(pos) instanceof CupboardBlockEntity cupboard) {
			player.openMenu(cupboard);
		}
		return InteractionResult.SUCCESS;
	}
}
