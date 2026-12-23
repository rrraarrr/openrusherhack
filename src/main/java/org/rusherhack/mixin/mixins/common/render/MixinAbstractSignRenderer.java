package org.rusherhack.mixin.mixins.common.render;

import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignRenderer.class)
public class MixinAbstractSignRenderer {
   @Inject(method = "submitSignText", at = @At("HEAD"), cancellable = true)
   private void onRenderSignText(CallbackInfo ci) {
      MixinHelper.onRenderSignText(ci);
   }
}
