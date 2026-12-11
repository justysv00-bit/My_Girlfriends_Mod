package com.justys.mygirlfriendsmod.food;

/**
 * How well something is baked. Stored on the item as a number (the enum's ordinal).
 * See docs/BAKING_AND_COOKING.md, section 4.4.
 */
public enum Doneness {
	RAW,
	UNDERBAKED,
	PERFECT,
	OVERBAKED,
	BURNT;

	public static Doneness byId(int id) {
		return values()[Math.max(0, Math.min(id, values().length - 1))];
	}
}
