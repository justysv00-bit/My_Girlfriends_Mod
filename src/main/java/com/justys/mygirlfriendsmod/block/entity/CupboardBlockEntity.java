package com.justys.mygirlfriendsmod.block.entity;

import com.justys.mygirlfriendsmod.food.Freshness;
import com.justys.mygirlfriendsmod.food.Perishable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Stores the cupboard's 27 items. Same as the icebox, without the ice. */
public class CupboardBlockEntity extends BaseContainerBlockEntity {
	public static final int SLOTS = 27;

	private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
	private long lastAgedAt = -1;

	public CupboardBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.CUPBOARD, pos, state);
	}

	/** Every 5 seconds: food inside ages at cupboard speed (bread lasts longer), then spoiled food turns rotten. */
	public void serverTick(ServerLevel level) {
		long now = level.getGameTime();
		if (now % 100 != 0) return;
		if (lastAgedAt < 0 || lastAgedAt > now) {
			lastAgedAt = now;
			return;
		}
		long elapsed = now - lastAgedAt;
		for (ItemStack stack : items) {
			Perishable p = Freshness.get(stack);
			if (p != null) {
				Freshness.age(stack, elapsed, p.cupboardRate());
			}
		}
		lastAgedAt = now;
		Freshness.update(this, now);
		setChanged();
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("container.my_girlfriends_mod.cupboard");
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
		return ChestMenu.threeRows(containerId, inventory, this);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, items);
		lastAgedAt = input.getLongOr("LastAgedAt", -1L);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putLong("LastAgedAt", lastAgedAt);
	}
}
