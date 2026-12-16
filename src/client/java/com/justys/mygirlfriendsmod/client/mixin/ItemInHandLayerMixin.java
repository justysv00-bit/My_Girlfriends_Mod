package com.justys.mygirlfriendsmod.client.mixin;

import com.justys.mygirlfriendsmod.client.viewmodel.GunThirdPerson;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// third person: draws the guns 3d model in the hand instead of the flat item
@Mixin(ItemInHandLayer.class)
public class ItemInHandLayerMixin {
	@Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
	private void mgm$gunInHand(ArmedEntityRenderState state, ItemStackRenderState item, ItemStack itemStack, HumanoidArm arm,
			PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, CallbackInfo ci) {
		if (((RenderLayer<?, ?>) (Object) this).getParentModel() instanceof HumanoidModel<?> model
				&& GunThirdPerson.submit(model, state, arm, poseStack, collector, lightCoords)) ci.cancel();
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
