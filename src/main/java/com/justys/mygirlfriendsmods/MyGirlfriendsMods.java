package com.justys.mygirlfriendsmods;

import com.justys.mygirlfriendsmods.item.ModCreativeTabs;
import com.justys.mygirlfriendsmods.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entrypoint. Runs on both the client and a dedicated server,
 * so gameplay content (items, blocks, entities) gets registered from here.
 */
public class MyGirlfriendsMods implements ModInitializer {
	public static final String MOD_ID = "my_girlfriends_mods";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("My Girlfriend's Mods is loading!");

		// Order matters: items must exist before the creative tab lists them.
		ModItems.initialize();
		ModCreativeTabs.initialize();
	}

	/** Builds an ID in our namespace, e.g. id("flour") -> my_girlfriends_mods:flour */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
