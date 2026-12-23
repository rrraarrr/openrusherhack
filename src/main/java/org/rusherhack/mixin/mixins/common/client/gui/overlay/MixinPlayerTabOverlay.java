package org.rusherhack.mixin.mixins.common.client.gui.overlay;

import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerTabOverlay.class)
public class MixinPlayerTabOverlay {
   @Shadow
   @Final
   private static Comparator<PlayerInfo> PLAYER_COMPARATOR;

   @Inject(method = "getPlayerInfos", at = @At("RETURN"), cancellable = true)
   private void getPlayerInfos(CallbackInfoReturnable<List<PlayerInfo>> cir) {
      MixinHelper.getTabListPlayers(cir, PLAYER_COMPARATOR);
   }

   @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
   private void decorateName(PlayerInfo playerInfo, CallbackInfoReturnable<Component> cir) {
      MixinHelper.decorateName(playerInfo, cir);
   }

   @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getBackgroundColor(I)I"))
   private int getTablistItemColor(Options options, int n) {
      return MixinHelper.getTabListItemColor(options, n);
   }

   @ModifyConstant(method = "render", constant = @Constant(intValue = 20), require = 0)
   private int changeHeight(int n) {
      return MixinHelper.getTabListHeight(n);
   }

   @ModifyConstant(method = "render", constant = @Constant(intValue = Integer.MIN_VALUE))
   private int changeBackgroundColor(int n) {
      return MixinHelper.getTabListBackgroundColor(n);
   }

   @Inject(method = "renderPingIcon", at = @At("HEAD"), cancellable = true)
   private void renderPingIcon(GuiGraphics graphics, int n, int n2, int n3, PlayerInfo playerInfo, CallbackInfo ci) {
      MixinHelper.onRenderTablistPingIcon(graphics, n + n2, n3, playerInfo, ci);
   }
}
