package com.justys.mygirlfriendsmod.block;

import com.justys.mygirlfriendsmod.block.entity.CoolingRackBlockEntity;
import com.justys.mygirlfriendsmod.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A wire cooling rack with 9 slots. Hot baked goods cool down 4x faster here. */
public class CoolingRackBlock extends BaseEntityBlock {
	private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 4, 15);

	public CoolingRackBlock(Properties properties) {
		super(properties);
	}

	// No @Override on purpose (see IceboxBlock).
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	// No @Override on purpose (see IceboxBlock).
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CoolingRackBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (!(level instanceof ServerLevel)) return null;
		return createTickerHelper(type, ModBlockEntities.COOLING_RACK, (l, pos, s, rack) -> rack.serverTick((ServerLevel) l));
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (level instanceof ServerLevel && level.getBlockEntity(pos) instanceof CoolingRackBlockEntity rack) {
			player.openMenu(rack);
		}
		return InteractionResult.SUCCESS;
	}
}
