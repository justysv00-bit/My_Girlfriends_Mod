package com.justys.mygirlfriendsmod.client.mixin;

import com.justys.mygirlfriendsmod.client.GunClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// no crosshair while ur holding a gun, u aim with the sights
@Mixin(Hud.class)
public class HudMixin {
	@Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
	private void mgm$noCrosshairWithGun(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (GunClient.holdingGun()) ci.cancel();
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
