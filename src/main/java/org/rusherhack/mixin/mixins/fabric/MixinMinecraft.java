package org.rusherhack.mixin.mixins.fabric;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraft {
   @Inject(method = "<init>", at = @At("RETURN"))
   private void preStart(CallbackInfo ci) {
      System.out.println("FABRIC LOADED");
   }
}
