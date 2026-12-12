package com.justys.mygirlfriendsmod.backpack;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

/**
 * The server side of an open backpack. The client sees an ordinary chest screen.
 *
 * Anti-dupe rules (the classic backpack bug is moving or dropping the backpack
 * while it's open, so its items exist twice):
 * 1. The backpack's own slot is locked: you can't click, drop, swap or number-key it.
 * 2. If the backpack is ever not in that slot anymore (or the player dies), the menu closes.
 * 3. Every click checks rule 2 first, and the items are saved after every change.
 * 4. Backpacks and shulker boxes can't go inside (BackpackContainer.canPlaceItem).
 */
public class BackpackMenu extends ChestMenu {
	private final BackpackContainer contents;
	private final ItemStack backpack;
	/** Where the backpack is in the player's inventory: 0-8 hotbar, 40 offhand. */
	private final int inventorySlot;
	/** The same slot as a menu slot number, or -1 if it isn't shown (offhand). */
	private final int menuSlot;

	public BackpackMenu(int containerId, Inventory inventory, BackpackContainer contents, BackpackTier tier,
			ItemStack backpack, int inventorySlot) {
		super(tier.menuType(), containerId, inventory, contents, tier.rows());
		this.contents = contents;
		this.backpack = backpack;
		this.inventorySlot = inventorySlot;
		this.menuSlot = toMenuSlot(inventorySlot, tier.slots());
	}

	/**
	 * Chest menus list the backpack's slots first, then the player's 27 main slots
	 * (inventory 9-35), then the hotbar (inventory 0-8). The offhand isn't shown.
	 */
	private static int toMenuSlot(int inventorySlot, int backpackSlots) {
		if (inventorySlot >= 0 && inventorySlot < 9) return backpackSlots + 27 + inventorySlot;
		if (inventorySlot >= 9 && inventorySlot < 36) return backpackSlots + (inventorySlot - 9);
		return -1;
	}

	@Override
	public boolean stillValid(Player player) {
		// "==" on purpose: it must be the very same stack object, not just an equal-looking copy.
		return player.isAlive() && player.getInventory().getItem(inventorySlot) == backpack;
	}

	@Override
	public void clicked(int slotIndex, int buttonNum, ContainerInput input, Player player) {
		boolean touchesBackpack = (menuSlot >= 0 && slotIndex == menuSlot)
				|| (input == ContainerInput.SWAP && buttonNum == inventorySlot);
		if (!stillValid(player) || touchesBackpack) {
			// Refuse, and tell the client what the slots really hold so its screen doesn't lie.
			sendAllDataToRemote();
			return;
		}
		super.clicked(slotIndex, buttonNum, input, player);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		if (stillValid(player)) {
			contents.save();
		}
	}
}
