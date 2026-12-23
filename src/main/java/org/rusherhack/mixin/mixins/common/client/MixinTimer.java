package org.rusherhack.mixin.mixins.common.client;

import net.minecraft.client.DeltaTracker.Timer;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Timer.class)
public class MixinTimer {
   @Shadow
   private float deltaTicks;

   @Inject(method = "advanceGameTime", at = @At(value = "FIELD", target = "Lnet/minecraft/client/DeltaTracker$Timer;lastMs:J", opcode = 181, ordinal = 0))
   private void advanceTime(long l, CallbackInfoReturnable<Integer> cir) {
      this.deltaTicks = this.deltaTicks * MixinHelper.getTimerSpeed();
   }
}
