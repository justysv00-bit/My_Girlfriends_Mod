package com.justys.mygirlfriendsmod.backpack;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * The open inventory of one backpack. Server only.
 *
 * Loads the items from the backpack stack when opened, and writes them back to
 * the same stack after every change, so the saved copy is never out of date.
 */
public class BackpackContainer extends SimpleContainer {
	private final ItemStack backpack;

	public BackpackContainer(ItemStack backpack, int size) {
		super(size);
		this.backpack = backpack;
		NonNullList<ItemStack> items = NonNullList.withSize(size, ItemStack.EMPTY);
		backpack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
		for (int i = 0; i < size; i++) {
			getItems().set(i, items.get(i));
		}
	}

	/**
	 * No backpacks or shulker boxes inside a backpack. Nesting them would let one item carry
	 * thousands of items, which makes huge save data and can lag or break a server.
	 */
	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return !BackpackItem.isBackpack(stack) && !stack.is(ItemTags.SHULKER_BOXES);
	}

	@Override
	public void setChanged() {
		super.setChanged();
		save();
	}

	/** Writes the current items onto the backpack stack. */
	public void save() {
		backpack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(getItems()));
	}
}
