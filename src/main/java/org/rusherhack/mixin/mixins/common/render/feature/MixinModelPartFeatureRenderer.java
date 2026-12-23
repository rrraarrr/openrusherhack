package org.rusherhack.mixin.mixins.common.render.feature;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.feature.ModelPartFeatureRenderer;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ModelPartFeatureRenderer.class)
public class MixinModelPartFeatureRenderer {
   @WrapOperation(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/geom/ModelPart;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V",
         ordinal = 0
      )
   )
   private void onRenderBaseModelPart(ModelPart modelPart, PoseStack poseStack, VertexConsumer consumer, int n, int n2, int n3, Operation<Void> operation) {
      if (!MixinHelper.shouldCancelBaseFeatureRendering()) {
         operation.call(new Object[]{modelPart, poseStack, consumer, n, n2, n3});
      }
   }
}
