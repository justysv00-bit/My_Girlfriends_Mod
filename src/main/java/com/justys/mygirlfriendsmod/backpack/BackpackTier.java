package com.justys.mygirlfriendsmod.backpack;

import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ChestMenu;

/**
 * The five backpack tiers. Each tier is one more row of 9 slots.
 * Upgrade recipes keep everything inside (see docs/RECIPES.md).
 *
 * We reuse vanilla's chest screens (9x2 ... 9x6), so no client code is needed
 * and the mod stays simple to run on a dedicated server.
 */
public enum BackpackTier {
	LEATHER(2),
	IRON(3),
	GOLD(4),
	DIAMOND(5),
	NETHERITE(6);

	private final int rows;

	BackpackTier(int rows) {
		this.rows = rows;
	}

	public int rows() {
		return rows;
	}

	public int slots() {
		return rows * 9;
	}

	public MenuType<ChestMenu> menuType() {
		return switch (rows) {
			case 2 -> MenuType.GENERIC_9x2;
			case 3 -> MenuType.GENERIC_9x3;
			case 4 -> MenuType.GENERIC_9x4;
			case 5 -> MenuType.GENERIC_9x5;
			default -> MenuType.GENERIC_9x6;
		};
	}
}
