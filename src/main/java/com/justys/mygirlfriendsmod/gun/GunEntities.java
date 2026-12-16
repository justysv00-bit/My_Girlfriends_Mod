package com.justys.mygirlfriendsmod.gun;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

// the things guns shoot that are real entities flying thru the world (rn just the grenade,
// bullets are instant so they dont need one)
public final class GunEntities {
	private GunEntities() {}

	private static final ResourceKey<EntityType<?>> GRENADE_KEY = ResourceKey.create(Registries.ENTITY_TYPE, MyGirlfriendsMod.id("grenade"));
	public static final EntityType<GrenadeEntity> GRENADE = Registry.register(BuiltInRegistries.ENTITY_TYPE, GRENADE_KEY,
			EntityType.Builder.<GrenadeEntity>of(GrenadeEntity::new, MobCategory.MISC).noLootTable().sized(0.3F, 0.3F)
					.clientTrackingRange(8).updateInterval(2).build(GRENADE_KEY));

	public static void initialize() {
		// just makes the class load so the entity gets registered
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
