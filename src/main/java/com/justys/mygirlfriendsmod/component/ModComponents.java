package com.justys.mygirlfriendsmod.component;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;

/**
 * Custom data we attach to item stacks ("data components").
 * They are saved with the item and sent to the client so tooltips can show them.
 */
public final class ModComponents {
	private ModComponents() {}

	/**
	 * When this food was "made", in world game time (ticks).
	 * Its age is (now - this). Storage like the icebox moves this value forward
	 * so food ages slower while it's kept cold.
	 */
	public static final DataComponentType<Long> FRESHNESS = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			MyGirlfriendsMod.id("freshness"),
			DataComponentType.<Long>builder().persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG).build());

	public static void initialize() {
		MyGirlfriendsMod.LOGGER.info("Registered data components");
	}
}
