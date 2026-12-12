package com.justys.mygirlfriendsmod.food;

/** The oven dial. OFF doesn't burn fuel. */
public enum OvenTemperature {
	OFF(0),
	LOW(160),
	MEDIUM(180),
	HIGH(220);

	public final int celsius;

	OvenTemperature(int celsius) {
		this.celsius = celsius;
	}

	public OvenTemperature next() {
		return values()[(ordinal() + 1) % values().length];
	}

	public static OvenTemperature byId(int id) {
		return values()[Math.floorMod(id, values().length)];
	}
}
