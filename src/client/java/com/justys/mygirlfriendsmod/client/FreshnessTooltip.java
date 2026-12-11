package com.justys.mygirlfriendsmod.client;

import com.justys.mygirlfriendsmod.component.ModComponents;
import com.justys.mygirlfriendsmod.food.Freshness;
import com.justys.mygirlfriendsmod.food.Perishable;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Adds a freshness line to food tooltips, e.g. "Fresh (spoils in ~35 min)".
 * Client-only: it just reads the FRESHNESS value the server put on the item.
 */
public final class FreshnessTooltip {
	private FreshnessTooltip() {}

	public static void initialize() {
		ItemTooltipCallback.EVENT.register((stack, context, type, tooltip) -> {
			Perishable p = Freshness.get(stack);
			if (p == null) return;
			Long made = stack.get(ModComponents.FRESHNESS);
			if (made == null || Minecraft.getInstance().level == null) {
				tooltip.add(Component.translatable("tooltip.my_girlfriends_mod.perishable").withStyle(ChatFormatting.GRAY));
				return;
			}
			long now = Minecraft.getInstance().level.getGameTime();
			double left = Freshness.fractionLeft(stack, now);
			long minutes = Math.max(1, (long) (left * p.shelfLifeTicks()) / 1200);

			String stage;
			ChatFormatting color;
			if (left > 0.6) { stage = "fresh"; color = ChatFormatting.GREEN; }
			else if (left > 0.3) { stage = "good"; color = ChatFormatting.YELLOW; }
			else { stage = "stale"; color = ChatFormatting.GOLD; }

			tooltip.add(Component.translatable("tooltip.my_girlfriends_mod.freshness." + stage, minutes).withStyle(color));
		});
	}
}
