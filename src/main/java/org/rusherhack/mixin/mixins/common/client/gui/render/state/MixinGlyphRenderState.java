package org.rusherhack.mixin.mixins.common.client.gui.render.state;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GlyphRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GlyphRenderState.class)
public abstract class MixinGlyphRenderState {
   @Shadow
   public abstract TextRenderable renderable();

   @Inject(method = "textureSetup", at = @At("HEAD"), cancellable = true)
   private void textureSetup(CallbackInfoReturnable<TextureSetup> cir) {
      String str;
      try (GpuTextureView gpuTextureView = this.renderable().textureView()) {
         str = gpuTextureView.texture().getLabel();
      }

      if (str != null && str.startsWith("rusherhack:custom_font/")) {
         cir.setReturnValue(
            TextureSetup.singleTextureWithLightmap(this.renderable().textureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR))
         );
      }
   }
}
