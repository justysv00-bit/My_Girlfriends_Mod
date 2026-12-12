package com.justys.mygirlfriendsmod.client;

import com.justys.mygirlfriendsmod.component.ModComponents;
import com.justys.mygirlfriendsmod.food.Doneness;
import com.justys.mygirlfriendsmod.food.HotFood;
import com.justys.mygirlfriendsmod.food.Proofing;
import com.justys.mygirlfriendsmod.item.KitchenItems;
import net.minecraft.client.Minecraft;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** Tooltip lines for kitchen food: Hot, rising dough, how bread rose, starter, and doneness. */
public final class DonenessTooltip {
	private DonenessTooltip() {}

	public static void initialize() {
		ItemTooltipCallback.EVENT.register((stack, context, type, tooltip) -> {
			long now = Minecraft.getInstance().level != null ? Minecraft.getInstance().level.getGameTime() : 0;

			// Fresh from the oven or pan
			if (HotFood.isHot(stack, now)) {
				tooltip.add(Component.translatable("tooltip.my_girlfriends_mod.hot").withStyle(ChatFormatting.RED));
			}
			// Dough rising
			if (Proofing.isProofable(stack) && stack.has(ModComponents.PROOF_START)) {
				double p = Proofing.progress(stack, now);
				if (p < 1) {
					tooltip.add(Component.translatable("tooltip.my_girlfriends_mod.proof.rising", (int) (p * 100)).withStyle(ChatFormatting.GRAY));
				} else if (p < 4) {
					tooltip.add(Component.translatable("tooltip.my_girlfriends_mod.proof.proofed").withStyle(ChatFormatting.GREEN));
				} else {
					tooltip.add(Component.translatable("tooltip.my_girlfriends_mod.proof.overproofed").withStyle(ChatFormatting.GOLD));
				}
			}
			// How a bread rose
			Integer rise = stack.get(ModComponents.RISE);
			if (rise != null) {
				tooltip.add(Component.translatable("tooltip.my_girlfriends_mod.rise." + Proofing.Rise.values()[rise].name().toLowerCase())
						.withStyle(ChatFormatting.GRAY));
			}
			if (stack.is(KitchenItems.SOURDOUGH_STARTER) || stack.is(KitchenItems.DORMANT_SOURDOUGH_STARTER)) {
				tooltip.add(Component.translatable("tooltip.my_girlfriends_mod.starter").withStyle(ChatFormatting.GRAY));
			}

			Integer id = stack.get(ModComponents.DONENESS);
			if (id == null) return;
			Doneness doneness = Doneness.byId(id);
			ChatFormatting color = switch (doneness) {
				case PERFECT -> ChatFormatting.GREEN;
				case UNDERBAKED -> ChatFormatting.YELLOW;
				case OVERBAKED -> ChatFormatting.GOLD;
				default -> ChatFormatting.GRAY;
			};
			tooltip.add(Component.translatable("tooltip.my_girlfriends_mod.doneness." + doneness.name().toLowerCase()).withStyle(color));
		});
	}
}
