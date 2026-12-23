package org.rusherhack.mixin.mixins.common.network;

import com.mojang.patchy.MojangBlockListSupplier;
import java.util.function.Predicate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MojangBlockListSupplier.class)
public class MixinMojangBlockListSupplier {
   @Inject(method = "createBlockList", at = @At("HEAD"), cancellable = true)
   private void onCreateBlockList(CallbackInfoReturnable<Predicate<String>> cir) {
      cir.setReturnValue(null);
   }
}
