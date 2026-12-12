package com.justys.mygirlfriendsmod.block;

import com.justys.mygirlfriendsmod.block.entity.FryingPanBlockEntity;
import com.justys.mygirlfriendsmod.block.entity.ModBlockEntities;
import com.justys.mygirlfriendsmod.food.StoveRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Frying pan. Put it on a lit stove (or a campfire), right-click with food to fry it
 * (eggs, potatoes, raw meat and fish, cupcake batter for pancakes). It dings when done.
 * Take it off with an empty hand before it burns!
 */
public class FryingPanBlock extends BaseEntityBlock {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final IntegerProperty CONTENTS = IntegerProperty.create("contents", 0, 2);
	public static final int EMPTY = 0, COOKING = 1, DONE = 2;
	private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 3, 14);

	public FryingPanBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(CONTENTS, EMPTY));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, CONTENTS);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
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
		return new FryingPanBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (!(level instanceof ServerLevel)) return null;
		return createTickerHelper(type, ModBlockEntities.FRYING_PAN, (l, pos, s, pan) -> pan.serverTick((ServerLevel) l, pos));
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		StoveRecipes.Pan recipe = StoveRecipes.pan(stack);
		if (recipe == null || !(level.getBlockEntity(pos) instanceof FryingPanBlockEntity pan) || !pan.isEmpty()) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (level instanceof ServerLevel) {
			pan.put(stack.copyWithCount(1), recipe);
			stack.consume(1, player);
			level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4f, 1.6f);
			if (!Heat.isHeated(level, pos)) {
				player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.pan.no_heat"));
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (level.getBlockEntity(pos) instanceof FryingPanBlockEntity pan && !pan.isEmpty()) {
			if (level instanceof ServerLevel) {
				CookingPotBlock.give(player, pan.take());
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.4f, 1.2f);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}
}
