package com.justys.mygirlfriendsmod.client;

import com.justys.mygirlfriendsmod.harvest.LineMiner;
import com.justys.mygirlfriendsmod.harvest.MiningTool;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;

/**
 * "Toggle line mining" key, Left Ctrl by default (change it in Options > Controls > Gameplay).
 * Left Ctrl is also vanilla's sprint key, so the toggle only fires while you hold a pickaxe, shovel, axe or hoe.
 * The server keeps the on/off state and shows ON/OFF above the hotbar.
 */
public final class LineMiningKey {
	private LineMiningKey() {}

	public static final KeyMapping TOGGLE_LINE_MINING = new KeyMapping(
			"key.my_girlfriends_mod.toggle_line_mining", InputConstants.KEY_LCONTROL, KeyMapping.Category.GAMEPLAY);

	public static void initialize() {
		KeyMappingHelper.registerKeyMapping(TOGGLE_LINE_MINING);
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (TOGGLE_LINE_MINING.consumeClick()) {
				if (client.player != null
						&& MiningTool.of(client.player.getMainHandItem()) != null
						&& ClientPlayNetworking.canSend(LineMiner.TogglePayload.TYPE)) {
					ClientPlayNetworking.send(LineMiner.TogglePayload.INSTANCE);
				}
			}
		});
	}
}
