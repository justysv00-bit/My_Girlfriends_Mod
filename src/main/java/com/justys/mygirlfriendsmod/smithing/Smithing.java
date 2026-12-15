package com.justys.mygirlfriendsmod.smithing;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.item.ModCreativeTabs;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

/**
 * Blacksmithing. Phase 1: the forge, bellows, tongs, and hot iron that glows and cools.
 * The design is in docs/BLACKSMITHING.md. Called once from MyGirlfriendsMod.onInitialize().
 */
public final class Smithing {
    private Smithing() {}

    public static void initialize() {
        SmithingItems.initialize();
        SmithingBlocks.initialize();
        WorkpieceTicker.initialize();
        CreativeModeTabEvents.modifyOutputEvent(ModCreativeTabs.MAIN_TAB_KEY).register(output -> {
            output.accept(SmithingBlocks.FORGE);
            output.accept(SmithingBlocks.BELLOWS);
            output.accept(SmithingItems.TONGS);
            output.accept(SmithingItems.IRON_WORKPIECE);
        });
        MyGirlfriendsMod.LOGGER.info("Blacksmithing phase 1 is on: forge, bellows and tongs");
    }
}