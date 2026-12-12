package com.justys.mygirlfriendsmod.block.entity;

import com.justys.mygirlfriendsmod.block.FryingPanBlock;
import com.justys.mygirlfriendsmod.block.Heat;
import com.justys.mygirlfriendsmod.component.ModComponents;
import com.justys.mygirlfriendsmod.food.StoveRecipes;
import com.justys.mygirlfriendsmod.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** What's in the frying pan, and how long it has been frying. */
public class FryingPanBlockEntity extends BlockEntity {
	private ItemStack stack = ItemStack.EMPTY;
	private int progress;
	/** The recipe being fried, remembered so we know when it burns after turning into the result. */
	private int recipeTicks;

	public FryingPanBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.FRYING_PAN, pos, state);
	}

	public boolean isEmpty() {
		return stack.isEmpty();
	}

	public void put(ItemStack one, StoveRecipes.Pan recipe) {
		stack = one;
		progress = 0;
		recipeTicks = recipe.ticks();
		setContents(FryingPanBlock.COOKING);
	}

	public ItemStack take() {
		ItemStack out = stack;
		stack = ItemStack.EMPTY;
		progress = 0;
		setContents(FryingPanBlock.EMPTY);
		return out;
	}

	private void setContents(int contents) {
		if (level != null && getBlockState().getValue(FryingPanBlock.CONTENTS) != contents) {
			level.setBlock(worldPosition, getBlockState().setValue(FryingPanBlock.CONTENTS, contents), 3);
		}
		setChanged();
	}

	public void serverTick(ServerLevel level, BlockPos pos) {
		if (stack.isEmpty() || stack.is(ModItems.BURNT_LUMP) || !Heat.isHeated(level, pos)) return;
		progress++;
		if (progress % 20 == 0) {
			level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, 2, 0.15, 0.01, 0.15, 0.01);
			level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.15f, 1.8f); // sizzle
		}
		StoveRecipes.Pan recipe = StoveRecipes.pan(stack);
		if (recipe != null && progress >= recipe.ticks()) {
			ItemStack fried = new ItemStack(recipe.result(), recipe.count());
			fried.set(ModComponents.HOT_UNTIL, level.getGameTime() + 600);
			stack = fried;
			setContents(FryingPanBlock.DONE);
			level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1f, 1.5f);
		} else if (recipe == null && progress >= recipeTicks * 5 / 2) {
			stack = new ItemStack(ModItems.BURNT_LUMP);
			setContents(FryingPanBlock.DONE);
			level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1f);
		}
		setChanged();
	}

	/** Drop the food when broken. (No @Override on purpose: see IceboxBlock.) */
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null && !stack.isEmpty()) {
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, stack);
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		stack = input.read("Item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
		progress = input.getIntOr("Progress", 0);
		recipeTicks = input.getIntOr("RecipeTicks", 200);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		if (!stack.isEmpty()) output.store("Item", ItemStack.CODEC, stack);
		output.putInt("Progress", progress);
		output.putInt("RecipeTicks", recipeTicks);
	}
}
