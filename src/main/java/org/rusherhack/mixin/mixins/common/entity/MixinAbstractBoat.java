package org.rusherhack.mixin.mixins.common.entity;

import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBoat.class)
public class MixinAbstractBoat {
   @Inject(method = "setInput", at = @At("HEAD"), cancellable = true)
   private void setInput(boolean flag, boolean flag2, boolean flag3, boolean flag4, CallbackInfo ci) {
      MixinHelper.setBoatInput(AbstractBoat.class.cast(this), flag3, flag4, ci);
   }
}
