package com.justys.mygirlfriendsmod.block;

import com.justys.mygirlfriendsmod.block.entity.CookingPotBlockEntity;
import com.justys.mygirlfriendsmod.block.entity.ModBlockEntities;
import com.justys.mygirlfriendsmod.food.StoveRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Cooking pot. Put it on a lit stove (or a campfire).
 * 1. Right-click with a Water Bucket to fill it.
 * 2. Right-click with ingredients to add them (e.g. carrot, potato, beetroot, salt).
 * 3. When the ingredients make a recipe and there's heat, it cooks for 20 seconds (ding!).
 * 4. Right-click with a Bowl to serve. Sneak + empty hand takes the raw ingredients back out.
 */
public class CookingPotBlock extends BaseEntityBlock {
	public static final IntegerProperty CONTENTS = IntegerProperty.create("contents", 0, 2);
	public static final int EMPTY = 0, WATER = 1, STEW = 2;
	private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 10, 14);

	public CookingPotBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(CONTENTS, EMPTY));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CONTENTS);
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
		return new CookingPotBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (!(level instanceof ServerLevel)) return null;
		return createTickerHelper(type, ModBlockEntities.COOKING_POT, (l, pos, s, pot) -> pot.serverTick((ServerLevel) l, pos));
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof CookingPotBlockEntity pot)) return InteractionResult.TRY_WITH_EMPTY_HAND;
		boolean server = level instanceof ServerLevel;
		int contents = state.getValue(CONTENTS);

		if (stack.is(Items.WATER_BUCKET) && contents == EMPTY) {
			if (server) {
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
				pot.setContents(WATER);
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
				player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.pot.filled"));
			}
			return InteractionResult.SUCCESS;
		}
		if (stack.is(Items.BOWL) && contents == STEW) {
			if (server) {
				ItemStack serving = pot.takeServing();
				stack.consume(1, player);
				give(player, serving);
				level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 0.9f);
			}
			return InteractionResult.SUCCESS;
		}
		if (contents == WATER && StoveRecipes.canAddToPot(pot.ingredients(), stack.getItem())) {
			if (server && pot.addIngredient(stack.copyWithCount(1))) {
				player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.pot.added", stack.getHoverName()));
				stack.consume(1, player);
				level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.4f, 1.6f);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!(level instanceof ServerLevel) || !(level.getBlockEntity(pos) instanceof CookingPotBlockEntity pot)) {
			return InteractionResult.SUCCESS;
		}
		int contents = state.getValue(CONTENTS);
		if (contents == WATER && player.isShiftKeyDown()) {
			for (ItemStack stack : pot.takeIngredients()) give(player, stack);
		} else if (contents == EMPTY) {
			player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.pot.empty"));
		} else if (contents == STEW) {
			player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.pot.ready", pot.stew().getCount(), pot.stew().getHoverName()));
		} else if (StoveRecipes.pot(pot.ingredients()) == null) {
			player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.pot.needs_more"));
		} else if (!Heat.isHeated(level, pos)) {
			player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.pot.no_heat"));
		} else {
			player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.pot.cooking", pot.progressPercent()));
		}
		return InteractionResult.SUCCESS;
	}

	static void give(Player player, ItemStack stack) {
		if (!player.getInventory().add(stack)) {
			Containers.dropItemStack(player.level(), player.getX(), player.getY(), player.getZ(), stack);
		}
	}
}
