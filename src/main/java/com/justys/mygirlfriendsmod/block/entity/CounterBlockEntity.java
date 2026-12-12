package com.justys.mygirlfriendsmod.block.entity;

import com.justys.mygirlfriendsmod.block.CounterBlock;
import com.justys.mygirlfriendsmod.food.CounterRecipes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * What's on a kitchen counter: the base (e.g. dough), extras added on top (e.g. butter),
 * how many times it's been rolled, and the result once it's done.
 *
 * Slot 0 = base or finished result, slots 1-4 = extras.
 */
public class CounterBlockEntity extends BlockEntity {
	public static final int MAX_EXTRAS = 4;

	private final NonNullList<ItemStack> items = NonNullList.withSize(1 + MAX_EXTRAS, ItemStack.EMPTY);
	private int rolls;
	private boolean done;

	public CounterBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.COUNTER, pos, state);
	}

	public boolean isEmpty() {
		return items.get(0).isEmpty();
	}

	public boolean isDone() {
		return done;
	}

	public ItemStack base() {
		return items.get(0);
	}

	public List<Item> extras() {
		List<Item> list = new ArrayList<>();
		for (int i = 1; i < items.size(); i++) {
			if (!items.get(i).isEmpty()) list.add(items.get(i).getItem());
		}
		return list;
	}

	public int rolls() {
		return rolls;
	}

	public void place(ItemStack one) {
		items.set(0, one);
		rolls = 0;
		done = false;
		changed(CounterBlock.LUMP);
	}

	public boolean addExtra(ItemStack one) {
		for (int i = 1; i < items.size(); i++) {
			if (items.get(i).isEmpty()) {
				items.set(i, one);
				changed(CounterBlock.LUMP);
				return true;
			}
		}
		return false;
	}

	/** One roll. Returns the recipe if this roll finished it. */
	public CounterRecipes.Roll roll() {
		CounterRecipes.Roll recipe = CounterRecipes.find(base().getItem(), extras());
		if (recipe == null) return null;
		rolls++;
		if (rolls >= recipe.rolls()) {
			for (int i = 1; i < items.size(); i++) items.set(i, ItemStack.EMPTY);
			items.set(0, new ItemStack(recipe.result(), recipe.count()));
			done = true;
			changed(CounterBlock.ROLLED);
			return recipe;
		}
		changed(CounterBlock.LUMP);
		return null;
	}

	/** Takes everything off the counter. */
	public List<ItemStack> takeAll() {
		List<ItemStack> out = new ArrayList<>();
		for (int i = 0; i < items.size(); i++) {
			if (!items.get(i).isEmpty()) out.add(items.get(i));
			items.set(i, ItemStack.EMPTY);
		}
		rolls = 0;
		done = false;
		changed(CounterBlock.EMPTY);
		return out;
	}

	private void changed(int work) {
		setChanged();
		Level level = getLevel();
		if (level != null) {
			BlockState state = getBlockState();
			if (state.getValue(CounterBlock.WORK) != work) {
				level.setBlock(worldPosition, state.setValue(CounterBlock.WORK, work), 3);
			}
		}
	}

	/** Drop what's on the counter when it's broken. (No @Override on purpose: see IceboxBlock.) */
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level != null) {
			for (ItemStack stack : items) {
				if (!stack.isEmpty()) {
					Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, stack);
				}
			}
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		for (int i = 0; i < items.size(); i++) items.set(i, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, items);
		rolls = input.getIntOr("Rolls", 0);
		done = input.getIntOr("Done", 0) == 1;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putInt("Rolls", rolls);
		output.putInt("Done", done ? 1 : 0);
	}
}
