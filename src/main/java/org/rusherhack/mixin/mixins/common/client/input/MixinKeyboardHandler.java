package org.rusherhack.mixin.mixins.common.client.input;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class MixinKeyboardHandler {
   @Shadow
   @Final
   private Minecraft minecraft;

   @Inject(
      method = "keyPress",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;screen:Lnet/minecraft/client/gui/screens/Screen;", ordinal = 0, shift = Shift.BEFORE),
      cancellable = true
   )
   private void preKeyPress(long l, int n, KeyEvent keyEvent, CallbackInfo ci) {
      MixinHelper.onKeyPress(l, keyEvent.key(), keyEvent.scancode(), n, keyEvent.modifiers(), ci, -1);
   }

   @Inject(
      method = "keyPress",
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/platform/InputConstants;getKey(Lnet/minecraft/client/input/KeyEvent;)Lcom/mojang/blaze3d/platform/InputConstants$Key;",
         shift = Shift.BEFORE,
         ordinal = 1
      ),
      cancellable = true
   )
   private void onKeyPressInGame(long l, int n, KeyEvent keyEvent, CallbackInfo ci) {
      if (this.minecraft.screen == null) {
         MixinHelper.onKeyPress(l, keyEvent.key(), keyEvent.scancode(), n, keyEvent.modifiers(), ci, 0);
      }
   }

   @Inject(method = "keyPress", at = @At("RETURN"))
   private void postKeyPress(long l, int n, KeyEvent keyEvent, CallbackInfo ci) {
      MixinHelper.onKeyPress(l, keyEvent.key(), keyEvent.scancode(), n, keyEvent.modifiers(), ci, 1);
   }
}
