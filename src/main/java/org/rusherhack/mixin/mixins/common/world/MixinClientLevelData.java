package org.rusherhack.mixin.mixins.common.world;

import net.minecraft.client.multiplayer.ClientLevel.ClientLevelData;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevelData.class)
public class MixinClientLevelData {
   @Inject(method = "getDayTime", at = @At("RETURN"), cancellable = true)
   private void getDayTime(CallbackInfoReturnable<Long> cir) {
      MixinHelper.getDayTime(cir);
   }
}
