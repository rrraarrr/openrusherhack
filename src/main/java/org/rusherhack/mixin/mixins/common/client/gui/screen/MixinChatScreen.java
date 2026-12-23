package org.rusherhack.mixin.mixins.common.client.gui.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
public class MixinChatScreen {
   @Shadow
   protected EditBox input;

   @Inject(method = "onEdited", at = @At("RETURN"))
   private void postChatEdited(String str, CallbackInfo ci) {
      MixinHelper.postChatEdited(this.input);
   }

   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void renderChatInputHead(GuiGraphics graphics, int n, int n2, float f, CallbackInfo ci) {
      if (MixinHelper.onRenderChatInput(graphics, -1, this.input)) {
         ci.cancel();
      }
   }

   @Inject(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", shift = Shift.BEFORE),
      cancellable = true
   )
   private void renderChatInput(GuiGraphics graphics, int n, int n2, float f, CallbackInfo ci) {
      if (MixinHelper.onRenderChatInput(graphics, 0, this.input)) {
         ci.cancel();
      }
   }

   @Inject(method = "render", at = @At("RETURN"), cancellable = true)
   private void renderChatInputPost(GuiGraphics graphics, int n, int n2, float f, CallbackInfo ci) {
      if (MixinHelper.onRenderChatInput(graphics, 1, this.input)) {
         ci.cancel();
      }
   }
}
