package com.justys.mygirlfriendsmod.block.entity;

import com.justys.mygirlfriendsmod.block.CookingPotBlock;
import com.justys.mygirlfriendsmod.block.Heat;
import com.justys.mygirlfriendsmod.food.StoveRecipes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The cooking pot: water, up to 6 ingredients, cooking progress, and finished servings.
 * Slots 0-5 = ingredients, slot 6 = the finished stew (count = servings left).
 */
public class CookingPotBlockEntity extends BlockEntity {
	public static final int MAX_INGREDIENTS = 6;
	private final NonNullList<ItemStack> items = NonNullList.withSize(MAX_INGREDIENTS + 1, ItemStack.EMPTY);
	private int progress;

	public CookingPotBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.COOKING_POT, pos, state);
	}

	public int contents() {
		return getBlockState().getValue(CookingPotBlock.CONTENTS);
	}

	public List<Item> ingredients() {
		List<Item> list = new ArrayList<>();
		for (int i = 0; i < MAX_INGREDIENTS; i++) {
			if (!items.get(i).isEmpty()) list.add(items.get(i).getItem());
		}
		return list;
	}

	public ItemStack stew() {
		return items.get(MAX_INGREDIENTS);
	}

	public boolean addIngredient(ItemStack one) {
		for (int i = 0; i < MAX_INGREDIENTS; i++) {
			if (items.get(i).isEmpty()) {
				items.set(i, one);
				progress = 0;
				setChanged();
				return true;
			}
		}
		return false;
	}

	public void setContents(int contents) {
		if (level != null && contents() != contents) {
			level.setBlock(worldPosition, getBlockState().setValue(CookingPotBlock.CONTENTS, contents), 3);
		}
		setChanged();
	}

	/** Takes one serving. Empties the pot when the last serving is gone. */
	public ItemStack takeServing() {
		ItemStack stew = stew();
		if (stew.isEmpty()) return ItemStack.EMPTY;
		ItemStack one = stew.split(1);
		if (stew.isEmpty()) setContents(CookingPotBlock.EMPTY);
		setChanged();
		return one;
	}

	/** Takes the raw ingredients back out (the water stays). */
	public List<ItemStack> takeIngredients() {
		List<ItemStack> out = new ArrayList<>();
		for (int i = 0; i < MAX_INGREDIENTS; i++) {
			if (!items.get(i).isEmpty()) out.add(items.get(i));
			items.set(i, ItemStack.EMPTY);
		}
		progress = 0;
		setChanged();
		return out;
	}

	public int progressPercent() {
		return progress * 100 / StoveRecipes.POT_TICKS;
	}

	public void serverTick(ServerLevel level, BlockPos pos) {
		if (contents() != CookingPotBlock.WATER) return;
		StoveRecipes.Pot recipe = StoveRecipes.pot(ingredients());
		if (recipe == null || !Heat.isHeated(level, pos)) return;
		progress++;
		if (progress % 40 == 0) {
			level.sendParticles(ParticleTypes.BUBBLE_POP, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 4, 0.2, 0.02, 0.2, 0.01);
		}
		if (progress >= StoveRecipes.POT_TICKS) {
			for (int i = 0; i < MAX_INGREDIENTS; i++) items.set(i, ItemStack.EMPTY);
			items.set(MAX_INGREDIENTS, new ItemStack(recipe.result(), recipe.servings()));
			progress = 0;
			setContents(CookingPotBlock.STEW);
			level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1f, 1.5f);
		}
		setChanged();
	}

	/** Drop the contents when broken. (No @Override on purpose: see IceboxBlock.) */
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null) {
			for (ItemStack stack : items) {
				if (!stack.isEmpty()) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
			}
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		for (int i = 0; i < items.size(); i++) items.set(i, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, items);
		progress = input.getIntOr("Progress", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putInt("Progress", progress);
	}
}
