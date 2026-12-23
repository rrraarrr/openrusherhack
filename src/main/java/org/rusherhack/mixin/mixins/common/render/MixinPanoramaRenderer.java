package org.rusherhack.mixin.mixins.common.render;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.PanoramaRenderer;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PanoramaRenderer.class)
public class MixinPanoramaRenderer {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void onRenderPanorama(GuiGraphics graphics, int n, int n2, boolean flag, CallbackInfo ci) {
      MixinHelper.onRenderPanorama(graphics, ci);
   }
}
