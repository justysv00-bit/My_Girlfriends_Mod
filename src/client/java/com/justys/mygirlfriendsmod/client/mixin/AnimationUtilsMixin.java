package com.justys.mygirlfriendsmod.client.mixin;

import com.justys.mygirlfriendsmod.client.Gore;
import net.minecraft.client.model.AnimationUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// zombies put their arms out in front AFTER the normal posing, which would undo the ragdoll
// on a dead zombies arms. so when the model is a ragdoll rn that just doesnt happen
@Mixin(AnimationUtils.class)
public class AnimationUtilsMixin {
	@Inject(method = "animateZombieArms", at = @At("HEAD"), cancellable = true)
	private static void mgm$ragdollArms(CallbackInfo ci) {
		if (Gore.posing) ci.cancel();
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
