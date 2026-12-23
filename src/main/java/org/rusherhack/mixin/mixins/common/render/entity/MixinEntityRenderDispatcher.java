package org.rusherhack.mixin.mixins.common.render.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.Entity;
import org.rusherhack.mixin.MixinHelper;
import org.rusherhack.mixin.duck.ExtEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public class MixinEntityRenderDispatcher<E extends Entity, S extends EntityRenderState> {
   @Inject(method = "extractEntity", at = @At("RETURN"))
   private void extractEntity(E e, float f, CallbackInfoReturnable<EntityRenderState> cir) {
      MixinHelper.setEntityRenderStateEntity((EntityRenderState)cir.getReturnValue(), e, f);
   }

   @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
   private void preSubmit(
      EntityRenderState entityRenderState, CameraRenderState cameraRenderState, double d, double d2, double d3, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CallbackInfo ci
   ) {
      Entity entity = MixinHelper.getEntityRenderStateEntity(entityRenderState);
      if (entity != null) {
         boolean flag = MixinHelper.onRenderEntity(entity, entityRenderState, d, d2, d3, poseStack, submitNodeCollector, ci, -1);
         if (entityRenderState instanceof ExtEntityRenderState extEntityRenderState) {
            extEntityRenderState.rusherhack$setShouldRenderModel(flag);
         }
      }
   }

   @Inject(method = "submit", at = @At("RETURN"))
   private void postSubmit(
      EntityRenderState entityRenderState, CameraRenderState cameraRenderState, double d, double d2, double d3, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CallbackInfo ci
   ) {
      Entity entity = MixinHelper.getEntityRenderStateEntity(entityRenderState);
      if (entity != null) {
         MixinHelper.onRenderEntity(entity, entityRenderState, d, d2, d3, poseStack, submitNodeCollector, ci, 1);
      }
   }

   @WrapOperation(
      method = "submit",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V"
      )
   )
   private void submit(
      EntityRenderer<?, ?> entityRenderer, EntityRenderState entityRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, Operation<Void> operation
   ) {
      Entity entity = MixinHelper.getEntityRenderStateEntity(entityRenderState);
      if (entity == null) {
         operation.call(new Object[]{entityRenderer, entityRenderState, poseStack, submitNodeCollector, cameraRenderState});
      } else {
         SubmitNodeCollector submitNodeCollector2 = MixinHelper.onRenderEntityMain(entity, entityRenderState, poseStack, submitNodeCollector);
         if (!(entityRenderState instanceof ExtEntityRenderState extEntityRenderState && !extEntityRenderState.rusherhack$shouldRenderModel())) {
            operation.call(new Object[]{entityRenderer, entityRenderState, poseStack, submitNodeCollector2, cameraRenderState});
         }
      }
   }
}
