package com.justys.mygirlfriendsmod.client.mixin;

import com.justys.mygirlfriendsmod.backpack.BackpackSlot;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The creative inventory tab has no room for the backpack slot, and would otherwise draw it
 * on top of the hotbar. So in creative it's hidden; press the "Open backpack" key (B) instead.
 */
@Mixin(targets = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen$SlotWrapper")
public abstract class CreativeSlotWrapperMixin {
	@Shadow
	@Final
	private Slot target;

	@Inject(method = "isActive", at = @At("HEAD"), cancellable = true)
	private void my_girlfriends_mod$hideBackpackSlot(CallbackInfoReturnable<Boolean> cir) {
		if (this.target instanceof BackpackSlot) {
			cir.setReturnValue(false);
		}
	}
}
