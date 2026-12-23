package org.rusherhack.mixin.mixins.common.render.blaze3d;

import com.mojang.blaze3d.opengl.GlCommandEncoder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import org.lwjgl.opengl.GL32;
import org.rusherhack.mixin.duck.ExtRenderPipeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GlCommandEncoder.class)
public abstract class MixinGlCommandEncoder {
   @Inject(method = "applyPipelineState", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/opengl/GlStateManager;_polygonMode(II)V"))
   private void applyPipelineState$lineSmooth(RenderPipeline renderPipeline, CallbackInfo ci) {
      if (((ExtRenderPipeline)renderPipeline).rusherhack$getLineSmooth()) {
         GL32.glEnable(2881);
         GL32.glHint(3155, 4354);
      } else {
         GL32.glDisable(2881);
      }
   }
}
