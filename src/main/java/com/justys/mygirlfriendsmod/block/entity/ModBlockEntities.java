package com.justys.mygirlfriendsmod.block.entity;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.block.ModBlocks;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Block entity types: one per kind of block that needs to store data (items, timers). */
public final class ModBlockEntities {
	private ModBlockEntities() {}

	public static final BlockEntityType<OvenBlockEntity> OVEN =
			register("oven", OvenBlockEntity::new, ModBlocks.OVEN);

	public static final BlockEntityType<IceboxBlockEntity> ICEBOX =
			register("icebox", IceboxBlockEntity::new, ModBlocks.ICEBOX);

	public static final BlockEntityType<CupboardBlockEntity> CUPBOARD =
			register("cupboard", CupboardBlockEntity::new, ModBlocks.CUPBOARD);

	public static final BlockEntityType<CounterBlockEntity> COUNTER =
			register("counter", CounterBlockEntity::new, ModBlocks.COUNTER);

	public static final BlockEntityType<StoveBlockEntity> STOVE =
			register("stove", StoveBlockEntity::new, ModBlocks.STOVE);

	public static final BlockEntityType<CookingPotBlockEntity> COOKING_POT =
			register("cooking_pot", CookingPotBlockEntity::new, ModBlocks.COOKING_POT);

	public static final BlockEntityType<FryingPanBlockEntity> FRYING_PAN =
			register("frying_pan", FryingPanBlockEntity::new, ModBlocks.FRYING_PAN);

	public static final BlockEntityType<CoolingRackBlockEntity> COOLING_RACK =
			register("cooling_rack", CoolingRackBlockEntity::new, ModBlocks.COOLING_RACK);

	private static <T extends BlockEntity> BlockEntityType<T> register(String name,
			FabricBlockEntityTypeBuilder.Factory<? extends T> factory, Block... blocks) {
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, MyGirlfriendsMod.id(name),
				FabricBlockEntityTypeBuilder.<T>create(factory, blocks).build());
	}

	public static void initialize() {
		MyGirlfriendsMod.LOGGER.info("Registered block entities");
	}
}
