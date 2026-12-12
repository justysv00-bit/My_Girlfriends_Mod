package com.justys.mygirlfriendsmod.menu;

import com.justys.mygirlfriendsmod.block.entity.OvenBlockEntity;
import com.justys.mygirlfriendsmod.food.BakingRecipes;
import com.justys.mygirlfriendsmod.food.OvenFuel;
import com.justys.mygirlfriendsmod.food.OvenTemperature;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The oven's menu: 4 tray slots in a row, 1 fuel slot, the player's inventory,
 * and the oven's numbers (temperature, dial, fuel, progress) synced to the screen.
 */
public class OvenMenu extends AbstractContainerMenu {
	/** clickMenuButton id for the temperature dial. */
	public static final int BUTTON_DIAL = 0;

	// Slot positions, also used by OvenScreen to draw the bars.
	public static final int TRAY_X = 30;
	public static final int TRAY_Y = 20;
	public static final int FUEL_X = 30;
	public static final int FUEL_Y = 53;

	private static final int OVEN_END = OvenBlockEntity.SLOTS;
	private static final int INVENTORY_END = OVEN_END + Inventory.INVENTORY_SIZE;

	private final Container container;
	private final ContainerData data;

	/** Client side: the real numbers arrive from the server. */
	public OvenMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(OvenBlockEntity.SLOTS), new SimpleContainerData(OvenBlockEntity.DATA_COUNT));
	}

	/** Server side: backed by the oven block entity. */
	public OvenMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
		super(ModMenuTypes.OVEN, containerId);
		checkContainerSize(container, OvenBlockEntity.SLOTS);
		checkContainerDataCount(data, OvenBlockEntity.DATA_COUNT);
		this.container = container;
		this.data = data;
		container.startOpen(inventory.player);

		for (int tray = 0; tray < OvenBlockEntity.TRAYS; tray++) {
			addSlot(new Slot(container, tray, TRAY_X + tray * SLOT_SIZE, TRAY_Y, Slot.Section.INPUT) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return BakingRecipes.forInput(stack.getItem()) != null;
				}
			});
		}
		addSlot(new Slot(container, OvenBlockEntity.FUEL_SLOT, FUEL_X, FUEL_Y, Slot.Section.INPUT) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return isFuel(stack);
			}
		});

		addStandardInventorySlots(inventory, 8, 84);
		addDataSlots(data);
	}

	private boolean isFuel(ItemStack stack) {
		return OvenFuel.isFuel(stack);
	}

	// ---------- Numbers for the screen ----------

	public int temperature() {
		return data.get(OvenBlockEntity.DATA_TEMP);
	}

	public OvenTemperature setting() {
		return OvenTemperature.byId(data.get(OvenBlockEntity.DATA_SETTING));
	}

	public boolean isBurning() {
		return data.get(OvenBlockEntity.DATA_BURN) > 0;
	}

	/** 0 to 1: how much of the current piece of fuel is left. */
	public float fuelLeft() {
		int total = data.get(OvenBlockEntity.DATA_BURN_TOTAL);
		return total <= 0 ? 0 : Math.min(1f, data.get(OvenBlockEntity.DATA_BURN) / (float) total);
	}

	/** Percent of the way to Perfect for a tray (can go over 100). */
	public int progressPercent(int tray) {
		return data.get(OvenBlockEntity.DATA_PROGRESS + tray);
	}

	public boolean hasFuel() {
		return !container.getItem(OvenBlockEntity.FUEL_SLOT).isEmpty();
	}

	// ---------- Dial button ----------

	/** Runs on the server when the player clicks the dial button. */
	@Override
	public boolean clickMenuButton(Player player, int id) {
		if (id == BUTTON_DIAL) {
			data.set(OvenBlockEntity.DATA_SETTING, setting().next().ordinal());
			return true;
		}
		return false;
	}

	// ---------- Shift-click ----------

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		Slot slot = slots.get(slotIndex);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();

		if (slotIndex < OVEN_END) {
			// Oven → player inventory
			if (!moveItemStackTo(stack, OVEN_END, INVENTORY_END, true)) return ItemStack.EMPTY;
		} else if (isFuel(stack)) {
			if (!moveItemStackTo(stack, OvenBlockEntity.FUEL_SLOT, OvenBlockEntity.FUEL_SLOT + 1, false)) return ItemStack.EMPTY;
		} else if (BakingRecipes.forInput(stack.getItem()) != null) {
			if (!moveItemStackTo(stack, 0, OvenBlockEntity.TRAYS, false)) return ItemStack.EMPTY;
		} else {
			return ItemStack.EMPTY;
		}

		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return original;
	}

	@Override
	public boolean stillValid(Player player) {
		return container.stillValid(player);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		container.stopOpen(player);
	}
}
