package com.justys.mygirlfriendsmod.client.mixin;

import com.justys.mygirlfriendsmod.client.viewmodel.GunViewmodelRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// a mixin adds code into one of minecrafts own methods
// this one runs right before minecraft draws the first person hands, if ur holding a gun
// we draw its animated viewmodel and tell minecraft to skip its own hands and items
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class FirstPersonHandsAndItemsRendererMixin {
	@Inject(method = "submitHandsWithItems", at = @At("HEAD"), cancellable = true)
	private void mgm$drawGunViewmodel(float partialTicks, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
			PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state, CallbackInfo ci) {
		if (GunViewmodelRenderer.submit(poseStack, submitNodeCollector, playerState, state)) {
			ci.cancel();
		}
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
