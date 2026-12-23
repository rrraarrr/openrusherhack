package org.rusherhack.mixin.mixins.common.render;

import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BeaconRenderer.class)
public class MixinBeaconRenderer {
   @Inject(
      method = "submitBeaconBeam(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/resources/Identifier;FFIIIFF)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private static void onRenderBeaconBeam(CallbackInfo ci) {
      MixinHelper.onRenderBeaconBeam(ci);
   }
}
