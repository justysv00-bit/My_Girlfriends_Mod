package com.justys.mygirlfriendsmod.food;

import com.justys.mygirlfriendsmod.component.ModComponents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

/**
 * Food straight out of the oven or frying pan is too hot to eat for a minute.
 * Let it cool in your inventory, or 4x faster on a Cooling Rack.
 */
public final class HotFood {
	private HotFood() {}

	public static boolean isHot(ItemStack stack, long now) {
		Long until = stack.get(ModComponents.HOT_UNTIL);
		return until != null && now < until;
	}

	public static void initialize() {
		UseItemCallback.EVENT.register((player, level, hand) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (stack.has(DataComponents.FOOD) && isHot(stack, level.getGameTime())) {
				if (!level.isClientSide()) {
					player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.too_hot"));
				}
				return InteractionResult.FAIL;
			}
			return InteractionResult.PASS;
		});
	}
}
