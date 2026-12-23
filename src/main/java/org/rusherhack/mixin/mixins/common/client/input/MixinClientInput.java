package org.rusherhack.mixin.mixins.common.client.input;

import net.minecraft.client.player.ClientInput;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientInput.class)
public class MixinClientInput {
   @Inject(method = "hasForwardImpulse", at = @At("HEAD"), cancellable = true)
   private void hasForwardImpulse(CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.playerHasForwardImpulse(cir);
   }
}
