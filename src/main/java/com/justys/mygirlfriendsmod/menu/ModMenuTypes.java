package com.justys.mygirlfriendsmod.menu;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Custom screens ("menus") the server can open for a player. */
public final class ModMenuTypes {
	private ModMenuTypes() {}

	public static final MenuType<OvenMenu> OVEN = register("oven", OvenMenu::new);

	private static <T extends AbstractContainerMenu> MenuType<T> register(String name, MenuType.MenuSupplier<T> constructor) {
		return Registry.register(BuiltInRegistries.MENU, MyGirlfriendsMod.id(name), new MenuType<>(constructor, FeatureFlags.VANILLA_SET));
	}

	public static void initialize() {
		MyGirlfriendsMod.LOGGER.info("Registered menus");
	}
}
