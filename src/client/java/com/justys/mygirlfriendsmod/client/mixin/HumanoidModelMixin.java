package com.justys.mygirlfriendsmod.client.mixin;

import com.justys.mygirlfriendsmod.client.Gore;
import com.justys.mygirlfriendsmod.client.viewmodel.GunThirdPerson;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// third person: after minecraft poses the player, put the arms where the gun animation has them
// and the gore: a ragdoll gets put where it fell, bits that got shot off shrink to a stump
@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("RETURN"))
	private void mgm$gunArms(HumanoidRenderState state, CallbackInfo ci) {
		GunThirdPerson.poseArms((HumanoidModel<?>) (Object) this, state);
		Gore.posing = Gore.pose((HumanoidModel<?>) (Object) this, state);
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
