package com.justys.mygirlfriendsmod.mixin;

import com.justys.mygirlfriendsmod.gun.GunShooting;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

// a dead body normally goes poof after 1 second. bodies ragdoll now so they stay lying there a
// while longer before they go (the loot and xp still drop right when it dies, same as always)
@Mixin(LivingEntity.class)
public class LivingEntityMixin {
	@ModifyConstant(method = "tickDeath", constant = @Constant(intValue = 20))
	private int mgm$bodiesStay(int ticks) {
		return GunShooting.BODY_STAYS;
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
