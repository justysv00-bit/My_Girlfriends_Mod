package com.justys.mygirlfriendsmod.mixin;

import com.justys.mygirlfriendsmod.backpack.BackpackItem;
import com.justys.mygirlfriendsmod.backpack.BackpackSlot;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds the backpack slot to the player's inventory screen (survival and adventure).
 *
 * It's added last (menu slot 46), after every vanilla slot, so vanilla's slot numbers don't change.
 * This runs on both the server and the client, so both sides agree on the slots.
 */
@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin extends AbstractContainerMenu {
	protected InventoryMenuMixin(MenuType<?> menuType, int containerId) {
		super(menuType, containerId);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void my_girlfriends_mod$addBackpackSlot(Inventory inventory, boolean active, Player owner, CallbackInfo ci) {
		this.addSlot(new BackpackSlot(inventory));
	}

	/** Shift-clicking a backpack in your inventory puts it on, if the backpack slot is empty. */
	@Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
	private void my_girlfriends_mod$shiftClickBackpack(Player player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
		int backpackIndex = BackpackSlot.indexIn(this);
		if (backpackIndex < 0 || slotIndex < 9 || slotIndex >= 45) return;

		Slot from = this.slots.get(slotIndex);
		ItemStack stack = from.getItem();
		if (!BackpackItem.isBackpack(stack) || this.slots.get(backpackIndex).hasItem()) return;

		ItemStack before = stack.copy();
		if (this.moveItemStackTo(stack, backpackIndex, backpackIndex + 1, false)) {
			from.setByPlayer(ItemStack.EMPTY, before);
		}
		cir.setReturnValue(ItemStack.EMPTY);
	}

	/**
	 * Right-clicking the worn backpack (with nothing on your cursor) opens it
	 * instead of picking it up. Both sides skip the normal click; only the server opens it.
	 */
	@Override
	public void clicked(int slotIndex, int buttonNum, ContainerInput input, Player player) {
		int backpackIndex = BackpackSlot.indexIn(this);
		if (backpackIndex >= 0 && slotIndex == backpackIndex && input == ContainerInput.PICKUP && buttonNum == 1
				&& this.getCarried().isEmpty() && BackpackItem.isBackpack(this.slots.get(backpackIndex).getItem())) {
			if (player.level() instanceof ServerLevel) {
				BackpackItem.open(player, this.slots.get(backpackIndex).getItem(), BackpackSlot.INVENTORY_SLOT);
			}
			return;
		}
		super.clicked(slotIndex, buttonNum, input, player);
	}
}
