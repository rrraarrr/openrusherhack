package org.rusherhack.mixin.mixins.common.world;

import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnvironmentAttributeProbe.class)
public class MixinEnvironmentAttributeProbe {
   @Inject(method = "getValue", at = @At("RETURN"), cancellable = true)
   private <Value> void getValue(EnvironmentAttribute<Value> environmentAttribute, float f, CallbackInfoReturnable<Value> cir) {
      MixinHelper.getEnvironmentAttribute(environmentAttribute, cir);
   }
}
