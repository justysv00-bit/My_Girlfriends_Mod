package com.justys.mygirlfriendsmods.item;

import com.justys.mygirlfriendsmods.MyGirlfriendsMods;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** Our own "My Girlfriend's Mods" tab in the creative inventory. */
public final class ModCreativeTabs {
	private ModCreativeTabs() {}

	public static final ResourceKey<CreativeModeTab> MAIN_TAB_KEY = ResourceKey.create(
			BuiltInRegistries.CREATIVE_MODE_TAB.key(), MyGirlfriendsMods.id("main"));

	public static final CreativeModeTab MAIN_TAB = FabricCreativeModeTab.builder()
			.icon(() -> new ItemStack(ModItems.VANILLA_CUPCAKE))
			.title(Component.translatable("itemGroup.my_girlfriends_mods.main"))
			.displayItems((params, output) -> {
				// Listed in the order they appear in the tab.
				output.accept(ModItems.MIXING_BOWL);
				output.accept(ModItems.ROLLING_PIN);
				output.accept(ModItems.FLOUR);
				output.accept(ModItems.BUTTER);
				output.accept(ModItems.DOUGH);
				output.accept(ModItems.CUPCAKE_BATTER);
				output.accept(ModItems.VANILLA_CUPCAKE);
			})
			.build();

	public static void initialize() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, MAIN_TAB_KEY, MAIN_TAB);
	}
}
