package com.justys.mygirlfriendsmod.client.mixin;

import com.justys.mygirlfriendsmod.client.GunClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// left click with a gun fires it instead of punching or breaking blocks
@Mixin(Minecraft.class)
public class MinecraftMixin {
	// a left click just happened
	@Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
	private void mgm$fireGun(CallbackInfoReturnable<Boolean> cir) {
		if (GunClient.attackPressed()) cir.setReturnValue(false);
	}

	// left click is being held (this is the block breaking part)
	@Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
	private void mgm$noMiningWithGun(boolean down, CallbackInfo ci) {
		if (GunClient.holdingGun()) ci.cancel();
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
