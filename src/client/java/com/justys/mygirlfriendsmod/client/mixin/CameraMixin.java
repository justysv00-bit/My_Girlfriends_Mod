package com.justys.mygirlfriendsmod.client.mixin;

import com.justys.mygirlfriendsmod.client.GunClient;
import com.justys.mygirlfriendsmod.client.viewmodel.ViewmodelAnimator;
import net.minecraft.client.Camera;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// zooms the view in a bit when ur aiming down the sights, and leans it a bit when u strafe with a gun
// minecraft works out the fov once a frame so this is also where the aim amount gets updated
@Mixin(Camera.class)
public class CameraMixin {
	@Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
	private void mgm$aimZoom(float partialTicks, CallbackInfoReturnable<Float> cir) {
		ViewmodelAnimator.updateAim();
		float aim = ViewmodelAnimator.aimAmount();
		if (aim > 0) cir.setReturnValue(cir.getReturnValueF() * (1 - (1 - GunClient.AIM_ZOOM) * aim));
	}

	@Shadow
	@Final
	private Quaternionf rotation;

	// the view leans a tiny bit when u strafe with a gun out. setRotation is where minecraft
	// points the camera every frame so the lean gets added right after
	@Inject(method = "setRotation", at = @At("RETURN"))
	private void mgm$strafeTilt(float yRot, float xRot, CallbackInfo ci) {
		float tilt = GunClient.viewTilt();
		if (tilt != 0) this.rotation.rotateZ((float) Math.toRadians(tilt));
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
