package org.rusherhack.mixin.mixins.common.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public class MixinAvatarRenderer {
   @Inject(method = "submitNameTag", at = @At("HEAD"), cancellable = true)
   private void preSubmitNametag(AvatarRenderState avatarRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, CallbackInfo ci) {
      if (avatarRenderState.nameTag != null) {
         avatarRenderState.nameTag = MixinHelper.onRenderEntityNametag(MixinHelper.getCurrentRenderEntity(), avatarRenderState.nameTag, poseStack, submitNodeCollector, avatarRenderState.lightCoords, ci, -1);
      }
   }

   @Inject(method = "submitNameTag", at = @At("RETURN"), cancellable = true)
   private void postSubmitNametag(AvatarRenderState avatarRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, CallbackInfo ci) {
      if (avatarRenderState.nameTag != null) {
         MixinHelper.onRenderEntityNametag(MixinHelper.getCurrentRenderEntity(), avatarRenderState.nameTag, poseStack, submitNodeCollector, avatarRenderState.lightCoords, ci, 1);
      }
   }

   @Redirect(method = "extractFlightData", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;horizontalDistanceSqr()D"))
   private double getSpin(Vec3 vec) {
      return MixinHelper.shouldCancelElytraSpin() ? 0.0 : vec.horizontalDistanceSqr();
   }
}
