package com.justys.mygirlfriendsmod.block;

import com.justys.mygirlfriendsmod.block.entity.CounterBlockEntity;
import com.justys.mygirlfriendsmod.food.CounterRecipes;
import com.justys.mygirlfriendsmod.item.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Kitchen counter. You can roll dough on it:
 * 1. Right-click with dough (or wheat, pastry dough, cookie dough) to put it down.
 * 2. Right-click with extras like salt, butter or sugar to add them.
 * 3. Right-click with the rolling pin until it's done.
 * 4. Right-click with an empty hand to pick it up (this also takes back unfinished work).
 *
 * WORK shows what's on top: 0 nothing, 1 a lump of dough, 2 rolled out.
 */
public class CounterBlock extends Block implements EntityBlock {
	public static final IntegerProperty WORK = IntegerProperty.create("work", 0, 2);
	public static final int EMPTY = 0;
	public static final int LUMP = 1;
	public static final int ROLLED = 2;

	public CounterBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(WORK, EMPTY));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(WORK);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CounterBlockEntity(pos, state);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof CounterBlockEntity counter)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		boolean server = level instanceof ServerLevel;

		// Rolling pin: roll what's on the counter
		if (stack.is(ModItems.ROLLING_PIN)) {
			if (counter.isEmpty() || counter.isDone()) {
				if (server) player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.counter.nothing_to_roll"));
				return InteractionResult.SUCCESS;
			}
			if (server) {
				CounterRecipes.Roll recipe = CounterRecipes.find(counter.base().getItem(), counter.extras());
				if (recipe == null) {
					player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.counter.add_more"));
					return InteractionResult.SUCCESS;
				}
				CounterRecipes.Roll finished = counter.roll();
				level.playSound(null, pos, SoundEvents.WOOL.placeSound().orElseThrow().value(), SoundSource.BLOCKS, 0.8f, 0.8f + level.getRandom().nextFloat() * 0.3f);
				((ServerLevel) level).sendParticles(ParticleTypes.WHITE_ASH, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
						6, 0.25, 0.02, 0.25, 0.01);
				if (finished != null) {
					stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
					player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.counter.done",
							new ItemStack(finished.result()).getHoverName()));
				} else {
					player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.counter.rolling",
							new ItemStack(recipe.result()).getHoverName(), counter.rolls(), recipe.rolls()));
				}
			}
			return InteractionResult.SUCCESS;
		}

		// Empty counter: put down a base
		if (counter.isEmpty()) {
			if (!CounterRecipes.isBase(stack)) return InteractionResult.TRY_WITH_EMPTY_HAND;
			if (server) {
				counter.place(stack.copyWithCount(1));
				stack.consume(1, player);
				level.playSound(null, pos, SoundEvents.WOOL.placeSound().orElseThrow().value(), SoundSource.BLOCKS, 0.6f, 1.2f);
				player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.counter.placed"));
			}
			return InteractionResult.SUCCESS;
		}

		// Something already there: add an extra on top
		if (!counter.isDone()) {
			Item base = counter.base().getItem();
			List<Item> added = counter.extras();
			if (CounterRecipes.canAdd(base, added, stack.getItem())) {
				if (server && counter.addExtra(stack.copyWithCount(1))) {
					player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.counter.added", stack.getHoverName()));
					stack.consume(1, player);
					level.playSound(null, pos, SoundEvents.SAND.placeSound().orElseThrow().value(), SoundSource.BLOCKS, 0.6f, 1.4f);
				}
				return InteractionResult.SUCCESS;
			}
		}
		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	/** Empty hand: pick up whatever is on the counter. */
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof CounterBlockEntity counter) || counter.isEmpty()) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel) {
			for (ItemStack stack : counter.takeAll()) {
				if (!player.getInventory().add(stack)) {
					Containers.dropItemStack(player.level(), player.getX(), player.getY(), player.getZ(), stack);
				}
			}
			level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.4f, 1.2f);
		}
		return InteractionResult.SUCCESS;
	}
}
