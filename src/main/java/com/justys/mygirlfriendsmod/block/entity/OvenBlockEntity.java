package com.justys.mygirlfriendsmod.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SmokerMenu;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The oven's storage and logic (input, fuel and output slots, burn time, bake progress).
 *
 * For 0.2.0 it uses smoker recipes and the smoker screen, so it bakes cupcake batter
 * and cooks food twice as fast as a furnace. In 0.3.0 it gets its own baking recipes,
 * temperature dial and doneness levels (see docs/BAKING_AND_COOKING.md).
 */
public class OvenBlockEntity extends AbstractFurnaceBlockEntity {
	public OvenBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.OVEN, pos, state, RecipeType.SMOKING);
	}

	/** The title shown at the top of the oven screen. */
	@Override
	protected Component getDefaultName() {
		return Component.translatable("container.my_girlfriends_mod.oven");
	}

	/** Reuse the smoker's screen layout: input, fuel, output and the flame/arrow progress. */
	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return new SmokerMenu(containerId, inventory, this, this.dataAccess);
	}
}
