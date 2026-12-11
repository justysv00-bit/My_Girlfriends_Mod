package com.justys.mygirlfriendsmod.food;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;

/**
 * Once a second, checks every online player's inventory for food that's new (stamp it)
 * or past its shelf life (turn it rotten). Runs on the server only, so it's the same
 * in single player and on a multiplayer server.
 */
public final class SpoilageTicker {
	private SpoilageTicker() {}

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) return;
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				Freshness.update(player.getInventory(), server.overworld().getGameTime());
			}
		});
	}
}
