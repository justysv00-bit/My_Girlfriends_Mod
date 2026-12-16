package com.justys.mygirlfriendsmod.client.mixin;

import com.justys.mygirlfriendsmod.client.Gore;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// minecraft draws every mobs model a bit later than it decides to, all in 1 go. this tells Gore
// which body is being drawn right before each 1 so it knows whose holes to cut (mixin/CubeMixin)
@Mixin(ModelFeatureRenderer.class)
public class ModelFeatureRendererMixin {
	@Inject(method = "prepareModel", at = @At("HEAD"))
	private void mgm$goreBegin(ModelFeatureRenderer.Submit<?> submit, CallbackInfo ci) {
		Gore.begin(submit.state());
	}

	// the model just got posed and is about to be drawn: a tumbling animal gets its legs flopped here
	@Inject(method = "prepareModel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/Model;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"))
	private void mgm$goreFlop(ModelFeatureRenderer.Submit<?> submit, CallbackInfo ci) {
		Gore.flop(submit.model(), submit.state());
	}

	@Inject(method = "prepareModel", at = @At("RETURN"))
	private void mgm$goreEnd(ModelFeatureRenderer.Submit<?> submit, CallbackInfo ci) {
		Gore.end();
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
