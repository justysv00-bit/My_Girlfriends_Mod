package com.justys.mygirlfriendsmod.client.mixin;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.backpack.BackpackSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the slot frame for the backpack slot. The vanilla inventory picture doesn't have one there. */
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractRecipeBookScreen<InventoryMenu> {
	@Unique
	private static final Identifier SLOT_FRAME = MyGirlfriendsMod.id("container/backpack_slot_frame");

	protected InventoryScreenMixin(InventoryMenu menu, RecipeBookComponent<?> recipeBook, Inventory inventory, Component title) {
		super(menu, recipeBook, inventory, title);
	}

	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void my_girlfriends_mod$drawBackpackSlot(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
		// Slot positions are the top-left of the 16x16 item; the frame is 18x18 around it.
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_FRAME,
				this.leftPos + BackpackSlot.X - 1, this.topPos + BackpackSlot.Y - 1, 18, 18);
	}
}
