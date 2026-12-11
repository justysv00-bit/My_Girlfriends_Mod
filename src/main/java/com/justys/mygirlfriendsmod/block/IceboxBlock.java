package com.justys.mygirlfriendsmod.block;

import com.justys.mygirlfriendsmod.block.entity.IceboxBlockEntity;
import com.justys.mygirlfriendsmod.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The icebox: a 27-slot food chest that only keeps food cold while it has ice.
 *
 * - Right-click with Ice, Packed Ice, Blue Ice or a Snow Block to add cold time.
 * - Right-click with an empty hand (or anything else) to open it. The action bar
 *   shows how much ice time is left.
 * - The COLD block state shows the frosty texture and frost particles, and a
 *   scheduled tick switches it off when the ice runs out.
 *
 * In 0.3.0, food spoils 4x slower in here while it's COLD (see docs/BAKING_AND_COOKING.md).
 */
public class IceboxBlock extends BaseEntityBlock {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final BooleanProperty COLD = BooleanProperty.create("cold");

	public IceboxBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(COLD, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, COLD);
	}

	/** Face the player who places it, like a chest or furnace. */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	// Draw it as a normal block model. (No @Override on purpose: this method's name differs
	// between Minecraft versions, and without @Override it compiles either way.)
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new IceboxBlockEntity(pos, state);
	}

	/** Server only: lets the icebox age the food inside at icebox speed. */
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (!(level instanceof ServerLevel)) return null;
		return createTickerHelper(type, ModBlockEntities.ICEBOX, (l, pos, s, icebox) -> icebox.serverTick((ServerLevel) l));
	}

	/** Holding ice? Put it in. Holding anything else? Fall through to opening the icebox. */
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		int ticks = IceboxBlockEntity.coldTicksFor(stack);
		if (ticks <= 0) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (level instanceof ServerLevel serverLevel && level.getBlockEntity(pos) instanceof IceboxBlockEntity icebox) {
			icebox.addIce(serverLevel, ticks);
			stack.consume(1, player);
			icebox.showStatus(player);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (level instanceof ServerLevel && level.getBlockEntity(pos) instanceof IceboxBlockEntity icebox) {
			player.openMenu(icebox);
			icebox.showStatus(player);
		}
		return InteractionResult.SUCCESS;
	}

	/** Runs when the ice should have run out: turn off the cold look if it really has. */
	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (level.getBlockEntity(pos) instanceof IceboxBlockEntity icebox) {
			icebox.updateColdState(level);
		}
	}

	/** Client-only visuals: snowflakes drift off a cold icebox. */
	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (state.getValue(COLD) && random.nextInt(3) == 0) {
			double x = pos.getX() + random.nextDouble();
			double y = pos.getY() + 0.2 + random.nextDouble() * 0.6;
			double z = pos.getZ() + random.nextDouble();
			level.addParticle(ParticleTypes.SNOWFLAKE, x, y, z, 0.0, -0.01, 0.0);
		}
	}
}
