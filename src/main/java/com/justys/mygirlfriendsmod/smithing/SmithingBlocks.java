package com.justys.mygirlfriendsmod.smithing;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import java.util.function.Function;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Blocks for the forge (blacksmithing phase 1), registered here rather than in ModBlocks
 * so smithing stays in one package.
 */
public final class SmithingBlocks {
    private SmithingBlocks() {}

    /** Stone hearth with a charcoal fire. Glows brightly when lit. */
    public static final Block FORGE = register("forge", ForgeBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.5f)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(ForgeBlock.LIT) ? 14 : 0));

    /** Wood and leather bellows. */
    public static final Block BELLOWS = register("bellows", BellowsBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.0f));

    public static final BlockEntityType<ForgeBlockEntity> FORGE_ENTITY = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, MyGirlfriendsMod.id("forge"),
            FabricBlockEntityTypeBuilder.<ForgeBlockEntity>create(ForgeBlockEntity::new, FORGE).build());

    /** Same helper as ModBlocks: registers the block and the item you place it with. */
    private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory,
                                  BlockBehaviour.Properties properties) {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, MyGirlfriendsMod.id(name));
        Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(properties.setId(blockKey)));
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, MyGirlfriendsMod.id(name));
        Registry.register(BuiltInRegistries.ITEM, itemKey,
                new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey)));
        return block;
    }

    public static void initialize() {
        MyGirlfriendsMod.LOGGER.info("Registered forge and bellows");
    }
}