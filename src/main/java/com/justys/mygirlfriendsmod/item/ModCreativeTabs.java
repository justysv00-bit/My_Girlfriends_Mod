package com.justys.mygirlfriendsmod.item;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.block.ModBlocks;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** Our own "My Girlfriend's Mod" tab in the creative inventory. */
public final class ModCreativeTabs {
	private ModCreativeTabs() {}

	public static final ResourceKey<CreativeModeTab> MAIN_TAB_KEY = ResourceKey.create(
			BuiltInRegistries.CREATIVE_MODE_TAB.key(), MyGirlfriendsMod.id("main"));

	public static final CreativeModeTab MAIN_TAB = FabricCreativeModeTab.builder()
			.icon(() -> new ItemStack(ModItems.VANILLA_CUPCAKE))
			.title(Component.translatable("itemGroup.my_girlfriends_mod.main"))
			.displayItems((params, output) -> {
				// Listed in the order they appear in the tab.
				output.accept(ModBlocks.OVEN);
				output.accept(ModBlocks.ICEBOX);
				output.accept(ModBlocks.CUPBOARD);
				output.accept(ModBlocks.COUNTER);
				output.accept(ModBlocks.CUTTING_BOARD);
				output.accept(ModItems.MIXING_BOWL);
				output.accept(ModItems.ROLLING_PIN);
				output.accept(ModItems.FLOUR);
				output.accept(ModItems.BUTTER);
				output.accept(ModItems.DOUGH);
				output.accept(ModItems.CUPCAKE_BATTER);
				output.accept(ModItems.VANILLA_CUPCAKE);
				output.accept(ModItems.SPOILED_MILK_BUCKET);
				output.accept(ModItems.ROTTEN_EGG);
				output.accept(ModItems.RANCID_BUTTER);
				output.accept(ModItems.SPOILED_BATTER);
				output.accept(ModItems.MOLDY_FOOD);
			})
			.build();

	// the guns get their own tab called Weapons so theyre not mixed in with the food stuff
	public static final ResourceKey<CreativeModeTab> WEAPONS_TAB_KEY = ResourceKey.create(
			BuiltInRegistries.CREATIVE_MODE_TAB.key(), MyGirlfriendsMod.id("weapons"));

	public static final CreativeModeTab WEAPONS_TAB = FabricCreativeModeTab.builder()
			.icon(() -> new ItemStack(ModItems.LEVER_SHOTGUN))
			.title(Component.translatable("itemGroup.my_girlfriends_mod.weapons"))
			.displayItems((params, output) -> {
				output.accept(ModItems.FLINTLOCK_PISTOL);
				output.accept(ModItems.MUSKET);
				output.accept(ModItems.BLUNDERBUSS);
				output.accept(ModItems.LEVER_SHOTGUN);
				output.accept(ModItems.GRENADE_LAUNCHER);
				output.accept(ModBlocks.BULLETPROOF_GLASS);
			})
			.build();

	// Mu$hin disclaimer (for the weapons tab above)
	// I made this mod with my friend if you do not own the mod do not steal the assets and animations

	public static void initialize() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, MAIN_TAB_KEY, MAIN_TAB);
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, WEAPONS_TAB_KEY, WEAPONS_TAB);
	}
}
