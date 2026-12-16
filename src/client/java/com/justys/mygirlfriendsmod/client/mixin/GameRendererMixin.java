package com.justys.mygirlfriendsmod.client.mixin;

import com.justys.mygirlfriendsmod.client.viewmodel.ViewmodelAnimator;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// stops the arms swaying side to side when u walk with a gun out
// minecraft bobs 2 things when u walk: the whole view, and the hands a bit extra on top. this
// only skips the hands one (and only while a gun is on screen) so the gun stays where the
// animation puts it. the view bob setting still works like normal for everything else
@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Unique
	private boolean mgm$drawingHands;

	@Inject(method = "renderItemInHand", at = @At("HEAD"))
	private void mgm$handsStart(CallbackInfo ci) {
		mgm$drawingHands = true;
	}

	@Inject(method = "renderItemInHand", at = @At("RETURN"))
	private void mgm$handsEnd(CallbackInfo ci) {
		mgm$drawingHands = false;
	}

	@Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
	private void mgm$noGunSway(CallbackInfo ci) {
		if (mgm$drawingHands && !ViewmodelAnimator.shownGun().isEmpty()) ci.cancel();
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
