package com.justys.mygirlfriendsmod.block;

import com.justys.mygirlfriendsmod.item.BakeryItems;
import com.justys.mygirlfriendsmod.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A wooden butter churn, worked by hand.
 *
 * 1. Right-click with a Milk Bucket to pour it in (you keep the empty bucket).
 * 2. Right-click with an empty hand to churn, again and again. Churning makes you a little hungry.
 * 3. After 8 churns it's Cream: sneak + right-click to scoop out 2 Cream...
 * 4. ...or keep churning. After 20 churns it's Butter: right-click to take 2 Butter.
 *
 * STAGE: 0 empty, 1 milk, 2 cream, 3 butter. CHURNS counts the churns.
 */
public class ButterChurnBlock extends Block {
	public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 3);
	public static final IntegerProperty CHURNS = IntegerProperty.create("churns", 0, 20);
	public static final int EMPTY = 0, MILK = 1, CREAM = 2, BUTTER = 3;
	public static final int CHURNS_FOR_CREAM = 8;
	public static final int CHURNS_FOR_BUTTER = 20;

	private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 16, 13);

	public ButterChurnBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(STAGE, EMPTY).setValue(CHURNS, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(STAGE, CHURNS);
	}

	// No @Override on purpose (see IceboxBlock).
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		if (stack.is(Items.MILK_BUCKET) && state.getValue(STAGE) == EMPTY) {
			if (level instanceof ServerLevel) {
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
				level.setBlock(pos, state.setValue(STAGE, MILK).setValue(CHURNS, 0), 3);
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
				player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.churn.filled"));
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		int stage = state.getValue(STAGE);
		if (!(level instanceof ServerLevel serverLevel)) {
			return stage == EMPTY ? InteractionResult.PASS : InteractionResult.SUCCESS;
		}
		switch (stage) {
			case EMPTY -> player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.churn.empty"));
			case BUTTER -> {
				give(player, new ItemStack(ModItems.BUTTER, 2));
				level.setBlock(pos, defaultBlockState(), 3);
				level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.5f, 1f);
			}
			default -> {
				if (stage == CREAM && player.isShiftKeyDown()) {
					give(player, new ItemStack(BakeryItems.CREAM, 2));
					level.setBlock(pos, defaultBlockState(), 3);
					level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.6f, 1f);
					break;
				}
				// Churn!
				int churns = Math.min(CHURNS_FOR_BUTTER, state.getValue(CHURNS) + 1);
				int newStage = churns >= CHURNS_FOR_BUTTER ? BUTTER : churns >= CHURNS_FOR_CREAM ? CREAM : MILK;
				level.setBlock(pos, state.setValue(CHURNS, churns).setValue(STAGE, newStage), 3);
				player.causeFoodExhaustion(0.05f);
				level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.5f, 0.7f + level.getRandom().nextFloat() * 0.3f);
				serverLevel.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
						4, 0.15, 0.05, 0.15, 0.05);
				if (newStage == BUTTER) {
					player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.churn.butter"));
				} else if (newStage == CREAM) {
					player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.churn.cream",
							CHURNS_FOR_BUTTER - churns));
				} else {
					player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.churn.churning",
							CHURNS_FOR_CREAM - churns));
				}
			}
		}
		return InteractionResult.SUCCESS;
	}

	private static void give(Player player, ItemStack stack) {
		if (!player.getInventory().add(stack)) {
			Containers.dropItemStack(player.level(), player.getX(), player.getY(), player.getZ(), stack);
		}
	}
}
