package org.rusherhack.mixin.mixins.common.client.gui.component;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.GuiMessage.Line;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.gui.components.ChatComponent$1")
public abstract class MixinChatComponentLineConsumer {
   @Shadow
   @Final
   ChatGraphicsAccess val$graphics;

   @WrapMethod(method = "accept")
   private void onRenderChatLine(Line line, int n, float f, Operation<Void> operation) {
      GuiGraphics graphics = MixinHelper.unwrapChatGraphics(this.val$graphics);
      if (graphics != null) {
         graphics.pose().pushMatrix();
      }

      operation.call(new Object[]{line, n, f});
      if (graphics != null) {
         graphics.pose().popMatrix();
      }
   }

   @WrapOperation(
      method = "accept(Lnet/minecraft/client/GuiMessage$Line;IF)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;handleMessage(IFLnet/minecraft/util/FormattedCharSequence;)Z"
      )
   )
   private boolean shouldDrawString(ChatGraphicsAccess chatGraphicsAccess, int n, float f, FormattedCharSequence formattedCharSequence, Operation<Boolean> operation, Line line) {
      GuiGraphics graphics = MixinHelper.unwrapChatGraphics(chatGraphicsAccess);
      if (graphics == null) {
         return (Boolean)operation.call(new Object[]{chatGraphicsAccess, n, f, formattedCharSequence});
      }

      Font font = MixinHelper.getChatFont(Minecraft.getInstance().font);
      int n2 = ARGB.color(f, -1);
      return !MixinHelper.shouldRenderString(chatGraphicsAccess, graphics, font, formattedCharSequence, 0, n, n2, line) ? false : (Boolean)operation.call(new Object[]{chatGraphicsAccess, n, f, formattedCharSequence});
   }
}
