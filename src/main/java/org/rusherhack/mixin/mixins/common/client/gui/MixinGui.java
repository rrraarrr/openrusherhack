package org.rusherhack.mixin.mixins.common.client.gui;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class MixinGui {
   @Shadow
   @Final
   private DebugScreenOverlay debugOverlay;

   @Inject(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Gui;renderBossOverlay(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V",
         shift = Shift.BEFORE
      )
   )
   private void onRenderHud(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
      MixinHelper.onRender2D(graphics, deltaTracker.getGameTimeDeltaPartialTick(false), 0);
   }

   @Inject(method = "renderTextureOverlay", at = @At("HEAD"), cancellable = true)
   private void onRenderTextureOverlay(GuiGraphics graphics, Identifier id, float f, CallbackInfo ci) {
      MixinHelper.onRenderOverlay(ci, 0);
   }

   @Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
   private void onRenderPortalOverlay(GuiGraphics graphics, float f, CallbackInfo ci) {
      MixinHelper.onRenderOverlay(ci, 1);
   }

   @Inject(method = "renderEffects", at = @At("HEAD"), cancellable = true)
   private void onRenderPotionEffects(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
      MixinHelper.onRenderOverlay(ci, 3);
   }

   @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
   private void onRenderScoreboardSidebar(CallbackInfo ci) {
      MixinHelper.onRenderOverlay(ci, 4);
   }

   @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
   private void onRenderCrosshair(CallbackInfo ci) {
      MixinHelper.onRenderOverlay(ci, 5);
   }

   @Inject(
      method = "renderSlot",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getPopTime()I", shift = Shift.BEFORE),
      cancellable = true
   )
   private void onRenderHotbarSlotItemPre(GuiGraphics graphics, int n, int n2, DeltaTracker deltaTracker, Player player, ItemStack stack, int n3, CallbackInfo ci) {
      MixinHelper.onRenderHotbarItem(graphics, n, n2, deltaTracker.getGameTimeDeltaTicks(), stack, ci, -1);
   }

   @Inject(
      method = "renderSlot",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphics;renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V",
         shift = Shift.AFTER
      ),
      cancellable = true
   )
   private void onRenderHotbarSlotItemPost(GuiGraphics graphics, int n, int n2, DeltaTracker deltaTracker, Player player, ItemStack stack, int n3, CallbackInfo ci) {
      MixinHelper.onRenderHotbarItem(graphics, n, n2, deltaTracker.getGameTimeDeltaTicks(), stack, ci, 1);
   }

   @WrapOperation(
      method = "renderChat",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/ChatComponent;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V"
      )
   )
   private void onRenderChat(ChatComponent chatComponent, GuiGraphics graphics, Font font, int n, int n2, int n3, boolean flag, boolean flag2, Operation<Void> operation) {
      operation.call(new Object[]{chatComponent, graphics, MixinHelper.getChatFont(font), n, n2, n3, flag, flag2});
   }
}
