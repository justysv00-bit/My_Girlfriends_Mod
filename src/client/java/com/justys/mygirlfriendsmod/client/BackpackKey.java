package com.justys.mygirlfriendsmod.client;

import com.justys.mygirlfriendsmod.backpack.OpenBackpackPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;

/**
 * "Open backpack" key, B by default (change it in Options > Controls > Inventory).
 * Opens the backpack you're wearing in the backpack slot. The server does the opening.
 */
public final class BackpackKey {
	private BackpackKey() {}

	public static final KeyMapping OPEN_BACKPACK = new KeyMapping(
			"key.my_girlfriends_mod.open_backpack", InputConstants.KEY_B, KeyMapping.Category.INVENTORY);

	public static void initialize() {
		KeyMappingHelper.registerKeyMapping(OPEN_BACKPACK);
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (OPEN_BACKPACK.consumeClick()) {
				if (client.player != null && ClientPlayNetworking.canSend(OpenBackpackPayload.TYPE)) {
					ClientPlayNetworking.send(OpenBackpackPayload.INSTANCE);
				}
			}
		});
	}
}
