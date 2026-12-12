package com.justys.mygirlfriendsmod.client;

import com.justys.mygirlfriendsmod.component.ModComponents;
import com.justys.mygirlfriendsmod.food.Doneness;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** Adds "Perfectly baked", "Underbaked"... to baked food tooltips. */
public final class DonenessTooltip {
	private DonenessTooltip() {}

	public static void initialize() {
		ItemTooltipCallback.EVENT.register((stack, context, type, tooltip) -> {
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
