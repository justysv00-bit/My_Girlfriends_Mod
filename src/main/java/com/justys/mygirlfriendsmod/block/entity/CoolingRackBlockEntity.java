package com.justys.mygirlfriendsmod.block.entity;

import com.justys.mygirlfriendsmod.component.ModComponents;
import com.justys.mygirlfriendsmod.food.Freshness;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** 9 slots where hot food cools 4x faster than in your inventory. */
public class CoolingRackBlockEntity extends BaseContainerBlockEntity {
	public static final int SLOTS = 9;
	private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);

	public CoolingRackBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.COOLING_RACK, pos, state);
	}

	public void serverTick(ServerLevel level) {
		long now = level.getGameTime();
		if (now % 20 != 0) return;
		for (ItemStack stack : items) {
			Long hot = stack.get(ModComponents.HOT_UNTIL);
			if (hot != null) {
				stack.set(ModComponents.HOT_UNTIL, hot - 60); // 3 extra seconds of cooling per second = 4x
			}
		}
		Freshness.update(this, now);
		setChanged();
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("container.my_girlfriends_mod.cooling_rack");
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	public int getContainerSize() {
		return SLOTS;
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return new DispenserMenu(containerId, inventory, this);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, items);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
	}
}
