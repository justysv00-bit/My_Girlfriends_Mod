package com.justys.mygirlfriendsmod.client;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.client.screen.OvenScreen;
import com.justys.mygirlfriendsmod.menu.ModMenuTypes;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.WritableRegistry;

/**
 * Client-only entrypoint. Rendering, screens and keybinds go here.
 * Code in src/client never runs on a dedicated server, which keeps the mod server-safe.
 */
public class MyGirlfriendsModClient implements ClientModInitializer {
	@Override
	@SuppressWarnings("unchecked")
	public void onInitializeClient() {
		MyGirlfriendsMod.LOGGER.info("My Girlfriend's Mod client is loading!");
		FreshnessTooltip.initialize();
		BackpackKey.initialize();
		LineMiningKey.initialize();
		DonenessTooltip.initialize();
		HeatTooltip.initialize();
		MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN,
				ModMenuTypes.OVEN, OvenScreen::new);
		GunClient.initialize();
	}
}
