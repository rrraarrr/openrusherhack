package org.rusherhack.mixin.mixins.common.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.Entity;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class MixinEntityRenderer<T extends Entity, S extends EntityRenderState> {
   @Inject(method = "submitNameTag", at = @At("HEAD"), cancellable = true)
   private void preSubmitNametag(S s, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, CallbackInfo ci) {
      if (s.nameTag != null) {
         s.nameTag = MixinHelper.onRenderEntityNametag(MixinHelper.getCurrentRenderEntity(), s.nameTag, poseStack, submitNodeCollector, s.lightCoords, ci, -1);
      }
   }

   @Inject(method = "submitNameTag", at = @At("RETURN"), cancellable = true)
   private void postSubmitNametag(S s, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, CallbackInfo ci) {
      if (s.nameTag != null) {
         MixinHelper.onRenderEntityNametag(MixinHelper.getCurrentRenderEntity(), s.nameTag, poseStack, submitNodeCollector, s.lightCoords, ci, 1);
      }
   }

   @Inject(method = "shouldShowName", at = @At("RETURN"), cancellable = true)
   private void shouldShowName(T t, double d, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.shouldShowEntityNametag(t, cir);
   }

   @Inject(
      method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;",
      at = @At("RETURN")
   )
   private void extractRenderState(T t, float f, CallbackInfoReturnable<EntityRenderState> cir) {
      MixinHelper.onRenderEntityState(t, f, cir);
   }
}
