package org.rusherhack.mixin.mixins.common.client.gui.screen;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.inventory.Slot;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public class MixinAbstractContainerScreen {
   @Inject(
      method = "keyPressed",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;onClose()V", shift = Shift.BEFORE),
      cancellable = true
   )
   private void onContainerClose(KeyEvent keyEvent, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.onContainerClose(cir);
   }

   @WrapMethod(method = "renderSlot")
   private void onRenderSlot(GuiGraphics graphics, Slot slot, int n, int n2, Operation<Void> operation) {
      CallbackInfo ci = new CallbackInfo("rusherhack_onRenderSlot", true);
      MixinHelper.onRenderItemSlot(graphics, slot, -1, ci);
      if (!ci.isCancelled()) {
         operation.call(new Object[]{graphics, slot, n, n2});
         MixinHelper.onRenderItemSlot(graphics, slot, 1, ci);
      }
   }
}
