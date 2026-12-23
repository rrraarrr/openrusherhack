package org.rusherhack.mixin.mixins.common.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.awt.Color;
import net.minecraft.client.model.geom.ModelPart;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelPart.class)
public class MixinModelPart {
   @Unique
   private Color rh_currentModelColor = null;

   @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V", at = @At("HEAD"))
   private void preRenderModelPart(PoseStack poseStack, VertexConsumer consumer, int n, int n2, int n3, CallbackInfo ci) {
      this.rh_currentModelColor = MixinHelper.getCurrentModelColor();
   }

   @ModifyVariable(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/model/geom/ModelPart;visible:Z", shift = Shift.BEFORE),
      argsOnly = true,
      ordinal = 2,
      require = 0
   )
   private int modifyColor(int n) {
      return this.rh_currentModelColor != null ? this.rh_currentModelColor.getRGB() : n;
   }
}
