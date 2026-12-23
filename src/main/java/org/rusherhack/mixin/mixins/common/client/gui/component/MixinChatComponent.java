package org.rusherhack.mixin.mixins.common.client.gui.component;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.GuiMessage.Line;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.util.ARGB;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(ChatComponent.class)
public class MixinChatComponent {
   @ModifyConstant(method = "addMessageToDisplayQueue", constant = @Constant(intValue = 100), require = 0)
   private int modifyLineLimitSize1(int n) {
      return MixinHelper.getChatLineLimit(n);
   }

   @ModifyConstant(method = "addMessageToQueue", constant = @Constant(intValue = 100), require = 0)
   private int modifyLineLimitSize2(int n) {
      return MixinHelper.getChatLineLimit(n);
   }

   @ModifyConstant(method = "addRecentChat", constant = @Constant(intValue = 100), require = 0)
   private int modifyLineLimitSize3(int n) {
      return MixinHelper.getChatLineLimit(n);
   }

   @Inject(method = "clearMessages", at = @At("HEAD"), cancellable = true, locals = LocalCapture.CAPTURE_FAILSOFT)
   private void onClearMessages(boolean flag, CallbackInfo ci) {
      MixinHelper.onClearChatMessages(ci, flag);
   }

   @WrapMethod(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V")
   private void onRenderChat(GuiGraphics graphics, Font font, int n, int n2, int n3, boolean flag, boolean flag2, Operation<Void> operation) {
      CallbackInfo ci = new CallbackInfo("", true);
      MixinHelper.onRenderChat(graphics, n, n2, n3, -1, ci);
      if (!ci.isCancelled()) {
         operation.call(new Object[]{graphics, font, n, n2, n3, flag, flag2});
         MixinHelper.onRenderChat(graphics, n, n2, n3, 1, ci);
      }
   }

   @ModifyVariable(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V", at = @At("HEAD"), argsOnly = true)
   private Font modifyChatFont(Font font) {
      return MixinHelper.getChatFont(font);
   }

   @ModifyVariable(
      method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
      at = @At("HEAD"),
      argsOnly = true
   )
   private Component preAddMessage(Component component) {
      return MixinHelper.onAddMessage(component);
   }

   @Inject(
      method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/ChatComponent;logChatMessage(Lnet/minecraft/client/GuiMessage;)V",
         shift = Shift.BEFORE,
         ordinal = 0
      ),
      cancellable = true
   )
   private void preAddMessage2(Component component, MessageSignature messageSignature, GuiMessageTag guiMessageTag, CallbackInfo ci) {
      if (component == null) {
         ci.cancel();
      }
   }

   @Inject(method = "method_75802", at = @At("HEAD"), cancellable = true, require = 0)
   private static void shouldRenderChatBackground(
      int n, int n2, ChatGraphicsAccess chatGraphicsAccess, int n3, float f, Line line, int n4, float f2, CallbackInfo ci
   ) {
      GuiGraphics graphics = MixinHelper.unwrapChatGraphics(chatGraphicsAccess);
      if (graphics != null) {
         int n5 = n - n4 * n2;
         int n6 = n5 - n2;
         int n7 = ARGB.black(f2 * f);
         graphics.pose().pushMatrix();

         try {
            Object[] args = MixinHelper.shouldRenderChatBackground(line, graphics, -4, n6, n3 + 8, n5, n7);
            if ((Boolean)args[0]) {
               int[] ints = (int[])args[1];
               chatGraphicsAccess.fill(ints[0], ints[1], ints[2], ints[3], (Integer)args[2]);
            }
         } finally {
            graphics.pose().popMatrix();
         }

         ci.cancel();
      }
   }
}
