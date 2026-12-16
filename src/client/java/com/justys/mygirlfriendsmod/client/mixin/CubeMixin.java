package com.justys.mygirlfriendsmod.client.mixin;

import com.justys.mygirlfriendsmod.client.Gore;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// every mob is made of boxes and this is where a box gets turned into triangles.
// if the body being drawn has a wound in this box, Gore draws it instead with the hole cut out of the skin
@Mixin(ModelPart.Cube.class)
public class CubeMixin {
	@Inject(method = "compile", at = @At("HEAD"), cancellable = true)
	private void mgm$cutHoles(PoseStack.Pose pose, VertexConsumer builder, int lightCoords, int overlayCoords, int color, CallbackInfo ci) {
		if (Gore.compile((ModelPart.Cube) (Object) this, pose, builder, lightCoords, overlayCoords, color)) ci.cancel();
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
