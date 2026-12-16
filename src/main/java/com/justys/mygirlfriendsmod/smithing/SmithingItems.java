package com.justys.mygirlfriendsmod.smithing;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

// Items for the forge (blacksmithing phase 1)
public final class SmithingItems {
    private SmithingItems() {}

    // Hold hot metal with these in your other hand, or you will burn your hand and drop it.
    public static final Item TONGS = register("tongs", Item::new, new Item.Properties().durability(256));

    // A piece of iron being forged. It remembers how hot it is, and how long it has been sparking (burnt). It is used to make tools and weapons.
    public static final Item IRON_WORKPIECE = register("iron_workpiece", Item::new, new Item.Properties().stacksTo(1));

    public static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties settings) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, MyGirlfriendsMod.id(name));
        Item item = factory.apply(settings.setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void initialize() {
        MyGirlfriendsMod.LOGGER.info("Registering smithing items");
    }
}
