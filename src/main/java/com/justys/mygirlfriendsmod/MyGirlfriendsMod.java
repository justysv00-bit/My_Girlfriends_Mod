package com.justys.mygirlfriendsmod;

import com.justys.mygirlfriendsmod.backpack.OpenBackpackPayload;
import com.justys.mygirlfriendsmod.block.ModBlocks;
import com.justys.mygirlfriendsmod.block.entity.ModBlockEntities;
import com.justys.mygirlfriendsmod.villager.ModVillagers;
import com.justys.mygirlfriendsmod.component.ModComponents;
import com.justys.mygirlfriendsmod.food.BakingRecipes;
import com.justys.mygirlfriendsmod.food.Freshness;
import com.justys.mygirlfriendsmod.menu.ModMenuTypes;
import com.justys.mygirlfriendsmod.gun.GunShooting;
import com.justys.mygirlfriendsmod.food.SpoilageTicker;
import com.justys.mygirlfriendsmod.item.ModTools;
import com.justys.mygirlfriendsmod.item.ModCreativeTabs;
import com.justys.mygirlfriendsmod.harvest.LineMiner;
import com.justys.mygirlfriendsmod.harvest.VeinMiner;
import com.justys.mygirlfriendsmod.item.BakeryItems;
import com.justys.mygirlfriendsmod.item.KitchenItems;
import com.justys.mygirlfriendsmod.food.HotFood;
import com.justys.mygirlfriendsmod.food.Proofing;
import com.justys.mygirlfriendsmod.item.ModItems;
import com.justys.mygirlfriendsmod.tree.TreeFeller;
import com.justys.mygirlfriendsmod.farming.ModCrops;   // new
import com.justys.mygirlfriendsmod.farming.SeedDrops;  // new
import com.justys.mygirlfriendsmod.smithing.Smithing;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entrypoint. Runs on both the client and a dedicated server,
 * so gameplay content (items, blocks, entities) gets registered from here.
 */
public class MyGirlfriendsMod implements ModInitializer {
	public static final String MOD_ID = "my_girlfriends_mod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("My Girlfriend's Mod is loading!");

		// Order matters: blocks before their block entities,
		// and everything before the creative tab lists it.
		ModComponents.initialize();
		ModItems.initialize();
		BakeryItems.initialize();
		KitchenItems.initialize();
		ModCrops.initialize();
		ModTools.initialize(); // hammers and excavators (3x3 mining)
		ModBlocks.initialize();
		ModBlockEntities.initialize();
		Smithing.initialize(); // blacksmithing: forge, bellows, tongs, hot iron
		ModVillagers.initialize(); // Baker villager, needs the oven
		ModMenuTypes.initialize();
		ModCreativeTabs.initialize();
		GunShooting.initialize();

		// Food spoilage (0.3.0)
		Freshness.initialize();
		SpoilageTicker.initialize();

		// Backpack slot: the "Open backpack" key sends this packet
		OpenBackpackPayload.initialize();

		// Hold Shift: axe fells the whole tree, pickaxe mines the whole ore vein
		TreeFeller.initialize();
		VeinMiner.initialize();
		LineMiner.initialize(); // Ctrl toggles straight-line mining with a pickaxe
		LOGGER.info("Tree felling and vein mining are on (hold Shift); line mining toggles with Ctrl");
		BakingRecipes.initialize();
		Proofing.initialize();
		HotFood.initialize();
		SeedDrops.initialize(); // Grass drops seeds for the new crops
	}

	/** Builds an ID in our namespace, e.g. id("flour") -> my_girlfriends_mod:flour */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
