package org.rusherhack.mixin.mixins.common.client.gui.screen;

import net.minecraft.client.gui.screens.PauseScreen;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public class MixinPauseScreen {
   @Inject(method = "method_72129", at = @At("HEAD"), cancellable = true)
   private void onDisconnect(CallbackInfo ci) {
      MixinHelper.onDisconnect(-1, ci);
   }
}
