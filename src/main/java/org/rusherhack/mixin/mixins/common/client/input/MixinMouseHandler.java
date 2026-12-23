package org.rusherhack.mixin.mixins.common.client.input;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.world.entity.player.Inventory;
import org.joml.Vector2i;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(MouseHandler.class)
public class MixinMouseHandler {
   @Inject(
      method = "onButton",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;set(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)V", shift = Shift.BEFORE),
      cancellable = true
   )
   private void onMousePress(long l, MouseButtonInfo mouseButtonInfo, int n, CallbackInfo ci) {
      MixinHelper.onMousePress(l, mouseButtonInfo.button(), n, mouseButtonInfo.modifiers(), ci, 0);
   }

   @Inject(
      method = "onButton",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getOverlay()Lnet/minecraft/client/gui/screens/Overlay;", shift = Shift.BEFORE),
      cancellable = true
   )
   private void onMousePress2(long l, MouseButtonInfo mouseButtonInfo, int n, CallbackInfo ci) {
      MixinHelper.onMousePress(l, mouseButtonInfo.button(), n, mouseButtonInfo.modifiers(), ci, -1);
   }

   @Inject(
      method = "onScroll",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;screen:Lnet/minecraft/client/gui/screens/Screen;", ordinal = 0, shift = Shift.BEFORE),
      cancellable = true
   )
   private void onMouseScroll(long l, double d, double d2, CallbackInfo ci) {
      MixinHelper.onMouseScroll(l, d, d2, ci);
   }

   @Inject(
      method = "onScroll",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;setSelectedSlot(I)V", shift = Shift.BEFORE),
      cancellable = true,
      locals = LocalCapture.CAPTURE_FAILSOFT
   )
   private void onHotbarScroll(
      long l, double d, double d2, CallbackInfo ci, boolean flag, double d3, double d4, double d5, Vector2i vector2i, int n, Inventory inventory
   ) {
      MixinHelper.onHotbarScroll(n, ci);
   }

   @Inject(
      method = "onMove",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isWindowActive()Z", ordinal = 0, shift = Shift.BEFORE),
      cancellable = true
   )
   private void onMouseMove(long l, double d, double d2, CallbackInfo ci) {
      MixinHelper.onMouseMove(l, d, d2, ci);
   }
}
