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

	/** How well a baked item came out (see food/Doneness). */
	public static final DataComponentType<Integer> DONENESS = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			MyGirlfriendsMod.id("doneness"),
			DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

	/** When this dough started rising, in game time (see food/Proofing). */
	public static final DataComponentType<Long> PROOF_START = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			MyGirlfriendsMod.id("proof_start"),
			DataComponentType.<Long>builder().persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG).build());

	/** How well a baked bread rose: 0 dense (not proofed), 1 well risen, 2 flat (overproofed). */
	public static final DataComponentType<Integer> RISE = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			MyGirlfriendsMod.id("rise"),
			DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

	/** Fresh out of the oven or pan: too hot to eat until this game time. */
	public static final DataComponentType<Long> HOT_UNTIL = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			MyGirlfriendsMod.id("hot_until"),
			DataComponentType.<Long>builder().persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG).build());

	// ---------- Blacksmithing ----------

	/** How hot a workpiece was (degrees C) at HEAT_TIME. Its heat now is worked out in smithing/Workpiece. */
	public static final DataComponentType<Integer> HEAT = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			MyGirlfriendsMod.id("heat"),
			DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

	/** When HEAT was measured, in world game time (ticks). */
	public static final DataComponentType<Long> HEAT_TIME = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			MyGirlfriendsMod.id("heat_time"),
			DataComponentType.<Long>builder().persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG).build());

	/** Seconds a workpiece spent too hot (sparking). Burnt iron makes a worse item. */
	public static final DataComponentType<Integer> BURN = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			MyGirlfriendsMod.id("burn"),
			DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());


	public static void initialize() {
		MyGirlfriendsMod.LOGGER.info("Registered data components");
	}
}
