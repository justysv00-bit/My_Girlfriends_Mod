package com.justys.mygirlfriendsmods.client;

import com.justys.mygirlfriendsmods.MyGirlfriendsMods;
import net.fabricmc.api.ClientModInitializer;

/**
 * Client-only entrypoint. Rendering, screens and keybinds go here.
 * Code in src/client never runs on a dedicated server, which keeps the mod server-safe.
 */
public class MyGirlfriendsModsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MyGirlfriendsMods.LOGGER.info("My Girlfriend's Mods client is loading!");
	}
}
