package com.justys.mygirlfriendsmod.food;

import com.justys.mygirlfriendsmod.component.ModComponents;
import com.justys.mygirlfriendsmod.item.BakeryItems;
import com.justys.mygirlfriendsmod.item.KitchenItems;
import com.justys.mygirlfriendsmod.item.ModItems;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Yeast doughs have to rise ("proof") before baking.
 *
 * - The clock starts when the dough is first in an inventory, icebox or cupboard.
 * - Unproofed → Proofed after the proof time → Overproofed after 4x the proof time.
 * - Cold slows rising: 4x slower in a cold icebox (like a real fridge).
 * - Baking it: unproofed bakes "Dense" (less filling), proofed bakes "Well risen" (+1 hunger),
 *   overproofed bakes "Flat" (half the saturation).
 */
public final class Proofing {
	private Proofing() {}

	public enum Rise { DENSE, RISEN, FLAT }

	/** Proof time in ticks (1 real-recipe hour = 1000 ticks = 50 seconds). */
	private static final Map<Item, Integer> TIMES = new HashMap<>();

	public static void initialize() {
		TIMES.put(ModItems.DOUGH, 1000);
		TIMES.put(BakeryItems.BAGUETTE_DOUGH, 1000);
		TIMES.put(BakeryItems.PRETZEL_DOUGH, 600);
		TIMES.put(BakeryItems.DINNER_ROLL_DOUGH, 1000);
		TIMES.put(BakeryItems.UNBAKED_STICKY_BUNS, 1000);
		TIMES.put(BakeryItems.BRIOCHE_DOUGH, 1500);
		TIMES.put(BakeryItems.UNBAKED_CROISSANT, 1500);
		TIMES.put(KitchenItems.SOURDOUGH_DOUGH, 4000);
	}

	public static boolean isProofable(ItemStack stack) {
		return !stack.isEmpty() && TIMES.containsKey(stack.getItem());
	}

	public static int proofTime(ItemStack stack) {
		return TIMES.getOrDefault(stack.getItem(), 0);
	}

	/** Starts the rising clock on new dough. Returns true if it changed the stack. */
	public static boolean stamp(ItemStack stack, long now) {
		if (isProofable(stack) && !stack.has(ModComponents.PROOF_START)) {
			stack.set(ModComponents.PROOF_START, now);
			return true;
		}
		return false;
	}

	/** 0 = just made, 1 = proofed, 4 = starting to overproof. */
	public static double progress(ItemStack stack, long now) {
		Long start = stack.get(ModComponents.PROOF_START);
		int time = proofTime(stack);
		if (start == null || time <= 0) return 0;
		return Math.max(0, (now - start) / (double) time);
	}

	public static Rise rise(ItemStack stack, long now) {
		double p = progress(stack, now);
		if (p < 1) return Rise.DENSE;
		if (p < 4) return Rise.RISEN;
		return Rise.FLAT;
	}

	/** Like Freshness.age: slows rising in cold storage. rate 0.25 = 4x slower. */
	public static void age(ItemStack stack, long elapsed, double rate) {
		Long start = stack.get(ModComponents.PROOF_START);
		if (start == null || elapsed <= 0 || rate == 1.0) return;
		stack.set(ModComponents.PROOF_START, start + (long) (elapsed * (1.0 - rate)));
	}
}
