package com.justys.mygirlfriendsmod.farming;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
/**
 * How you find the new seeds: breaking grass sometimes drops one, the same way it drops wheat seeds.
 *
 * Instead of replacing vanilla's grass loot table (which would clash with other mods),
 * we add one extra "pool" to it while it loads: 1 roll, an 8% chance, and if it hits,
 * one of the 8 plantables at random. Wheat seeds still drop as normal.
 */
public final class SeedDrops {
    private SeedDrops() {}

    private static final float CHANCE = 0.08f; // 8% chance to drop a seed when breaking grass

    private static final ResourceKey<LootTable> SHORT_GRASS = vanillaBlockTable("short_grass");
    private static final ResourceKey<LootTable> TALL_GRASS = vanillaBlockTable("tall_grass");

    public static void initialize() {
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            // Only touch the real vanilla tables, not a datapack that already replaced them.
            if (!source.isBuiltin()) return;
            if (!key.equals(SHORT_GRASS) && !key.equals(TALL_GRASS)) return;

            LootPool.Builder pool = LootPool.lootPool()
                    .setRolls(ContextIntProviders.exactly(1))
                    .when(LootItemRandomChanceCondition.randomChance(CHANCE));
            for (Item plantable : ModCrops.PLANTABLES) {
                pool.add(LootItem.lootTableItem(plantable));
            }
            tableBuilder.withPool(pool);
        });
    }

    private static ResourceKey<LootTable> vanillaBlockTable(String block) {
        return ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("blocks/" + block));
    }

}
