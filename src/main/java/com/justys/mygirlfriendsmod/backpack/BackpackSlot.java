package com.justys.mygirlfriendsmod.backpack;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The "wear your backpack" slot in the player's inventory screen, next to the shield slot.
 *
 * Where the backpack is stored: Minecraft players already have an unused "body" equipment slot
 * (inventory index 41, the one horses and wolves use for armor). Vanilla already saves it,
 * syncs it, drops it when you die and keeps it with /gamerule keepInventory, so we don't need
 * any save code of our own. We just add a slot so you can see and use it.
 */
public class BackpackSlot extends Slot {
	/** Inventory.SLOT_BODY_ARMOR */
	public static final int INVENTORY_SLOT = Inventory.SLOT_BODY_ARMOR;
	/** Right above the shield (offhand) slot, which is at 77, 62. */
	public static final int X = 77;
	public static final int Y = 44;

	/** Faint backpack outline shown while the slot is empty (textures/gui/sprites/container/slot/backpack.png). */
	public static final Identifier EMPTY_ICON = MyGirlfriendsMod.id("container/slot/backpack");

	public BackpackSlot(Inventory inventory) {
		super(inventory, INVENTORY_SLOT, X, Y, Slot.Section.EQUIPMENT);
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return BackpackItem.isBackpack(stack);
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public Identifier getNoItemIcon() {
		return EMPTY_ICON;
	}

	/** Finds the backpack slot's number in a menu, or -1 if the menu doesn't have one. */
	public static int indexIn(AbstractContainerMenu menu) {
		for (int i = 0; i < menu.slots.size(); i++) {
			if (menu.slots.get(i) instanceof BackpackSlot) return i;
		}
		return -1;
	}
}
