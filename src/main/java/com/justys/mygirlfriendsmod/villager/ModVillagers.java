package com.justys.mygirlfriendsmod.villager;

import com.google.common.collect.ImmutableSet;
import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.block.ModBlocks;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.fabricmc.fabric.api.registry.VillagerInteractionRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Villager jobs added by the mod.
 *
 * Baker (0.3.0): an unemployed villager who claims an Oven becomes a Baker, the same way a
 * lectern makes a librarian. Since Minecraft 26.1 the trades themselves are data files, not code:
 *   data/my_girlfriends_mod/villager_trade/baker/LEVEL/*.json   one file per trade
 *   data/my_girlfriends_mod/tags/villager_trade/baker/level_N  which trades belong to each level
 *   data/my_girlfriends_mod/trade_set/baker/level_N            how many of them a baker offers
 * So a server can rebalance bakers with a data pack, without touching Java.
 */
public final class ModVillagers {
	private ModVillagers() {}

	// ---------- Job site: the Oven ----------

	public static final ResourceKey<PoiType> BAKER_POI_KEY =
			ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, MyGirlfriendsMod.id("baker"));

	/**
	 * Every block state of the oven (any facing, lit or not) counts as the job site.
	 * 1 ticket = one villager per oven; 1 = how close they must stand to work at it (same as vanilla jobs).
	 */
	public static final Holder<PoiType> BAKER_POI = PoiTypes.register(
			BAKER_POI_KEY,
			ImmutableSet.copyOf(ModBlocks.OVEN.getStateDefinition().getPossibleStates()),
			1, 1);

	// ---------- The Baker ----------

	public static final ResourceKey<VillagerProfession> BAKER_KEY =
			ResourceKey.create(Registries.VILLAGER_PROFESSION, MyGirlfriendsMod.id("baker"));

	public static final VillagerProfession BAKER = Registry.register(
			BuiltInRegistries.VILLAGER_PROFESSION,
			BAKER_KEY,
			new VillagerProfession(
					// Name shown above the trade screen
					Component.translatable("entity.my_girlfriends_mod.villager.baker"),
					// Which job site a baker keeps, and which one makes a villager a baker
					poi -> poi.is(BAKER_POI_KEY),
					poi -> poi.is(BAKER_POI_KEY),
					// Items the baker picks up off the ground (none: farmers already collect wheat)
					ImmutableSet.of(),
					// Extra blocks the baker cares about (none)
					ImmutableSet.of(),
					// Sound when working at the oven: the butcher's smoker sizzle
					SoundEvents.VILLAGER_WORK_BUTCHER,
					tradeSets("baker")));

	/** Hero of the Village: bakers throw the player a treat. */
	public static final ResourceKey<LootTable> BAKER_GIFT = ResourceKey.create(Registries.LOOT_TABLE,
			MyGirlfriendsMod.id("gameplay/hero_of_the_village/baker_gift"));

	// ---------- Helpers ----------

	/** Level 1 (Novice) to 5 (Master) -> trade set my_girlfriends_mod:NAME/level_N. */
	private static Int2ObjectMap<ResourceKey<TradeSet>> tradeSets(String profession) {
		Int2ObjectMap<ResourceKey<TradeSet>> byLevel = new Int2ObjectOpenHashMap<>();
		for (int level = 1; level <= 5; level++) {
			byLevel.put(level, ResourceKey.create(Registries.TRADE_SET,
					MyGirlfriendsMod.id(profession + "/level_" + level)));
		}
		return byLevel;
	}

	/** Called from onInitialize(), after ModBlocks (the oven must exist first). */
	public static void initialize() {
		VillagerInteractionRegistries.registerGiftLootTable(BAKER_KEY, BAKER_GIFT);
		MyGirlfriendsMod.LOGGER.info("Registered villager professions");
	}
}
