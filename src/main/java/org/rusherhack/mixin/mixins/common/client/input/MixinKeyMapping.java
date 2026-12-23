package org.rusherhack.mixin.mixins.common.client.input;

import net.minecraft.client.KeyMapping;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public class MixinKeyMapping {
   @Redirect(method = "releaseAll", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;release()V"))
   private static void releaseKey(KeyMapping keyMapping) {
      MixinHelper.onReleaseKey(keyMapping);
   }

   @Inject(method = "isDown", at = @At("RETURN"), cancellable = true)
   private void isKeyMappingDown(CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.isKeyMappingDown(cir, KeyMapping.class.cast(this));
   }
}
