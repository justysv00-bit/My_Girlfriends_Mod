package com.justys.mygirlfriendsmod.client;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import net.fabricmc.api.ClientModInitializer;

/**
 * Client-only entrypoint. Rendering, screens and keybinds go here.
 * Code in src/client never runs on a dedicated server, which keeps the mod server-safe.
 */
public class MyGirlfriendsModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MyGirlfriendsMod.LOGGER.info("My Girlfriend's Mod client is loading!");
		FreshnessTooltip.initialize();
		BackpackKey.initialize();
		LineMiningKey.initialize();
	}
}
