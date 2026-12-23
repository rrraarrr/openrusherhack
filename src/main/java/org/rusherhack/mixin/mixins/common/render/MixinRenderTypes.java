package org.rusherhack.mixin.mixins.common.render;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderTypes.class)
public class MixinRenderTypes {
   @Inject(method = "armorEntityGlint", at = @At("HEAD"), cancellable = true)
   private static void armorEntityGlint(CallbackInfoReturnable<RenderType> cir) {
      if (MixinHelper.shouldUseStrongGlint()) {
         cir.setReturnValue(RenderTypes.entityGlint());
      }
   }
}
