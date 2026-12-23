package org.rusherhack.mixin.mixins.common.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraft {
   @Unique
   private Screen toScreen = null;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void postStartGame(CallbackInfo ci) {
      MixinHelper.postGameStart();
   }

   @Inject(method = "close", at = @At("HEAD"))
   private void shutdown(CallbackInfo ci) {
      MixinHelper.onGameShutdown();
   }

   @Inject(method = "continueAttack", at = @At("HEAD"))
   private void onContinueAttackHead(boolean flag, CallbackInfo ci) {
      MixinHelper.multiTaskHook(-1, null);
   }

   @Inject(method = "continueAttack", at = @At("RETURN"))
   private void onContinueAttackReturn(boolean flag, CallbackInfo ci) {
      MixinHelper.multiTaskHook(1, null);
   }

   @Redirect(
      method = "startUseItem",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;isDestroying()Z"),
      require = 0
   )
   private boolean isPlayerDestroying(MultiPlayerGameMode multiPlayerGameMode) {
      return MixinHelper.isPlayerDestroyingBlock(multiPlayerGameMode);
   }

   @Inject(method = "stop", at = @At("HEAD"), cancellable = true)
   private void stop(CallbackInfo ci) {
      MixinHelper.onGameStop(ci);
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void preTick(CallbackInfo ci) {
      MixinHelper.onTick(-1);
   }

   @Inject(method = "tick", at = @At("RETURN"))
   private void postTick(CallbackInfo ci) {
      MixinHelper.onTick(1);
   }

   @Inject(method = "resizeDisplay", at = @At("RETURN"))
   private void resizeDisplay(CallbackInfo ci) {
      MixinHelper.resizeDisplay();
   }

   @Inject(method = "setLevel", at = @At("HEAD"))
   private void preWorldLoad(CallbackInfo ci) {
      MixinHelper.loadWorld(true);
   }

   @Inject(method = "setLevel", at = @At("RETURN"))
   private void postWorldLoad(CallbackInfo ci) {
      MixinHelper.loadWorld(false);
   }

   @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
   private void preSetScreen(@Nullable Screen screen, CallbackInfo ci) {
      this.toScreen = MixinHelper.onSetScreen(screen, ci, -1);
   }

   @ModifyVariable(
      method = "setScreen",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;screen:Lnet/minecraft/client/gui/screens/Screen;", ordinal = 0),
      ordinal = 0,
      argsOnly = true
   )
   private Screen modifyScreen(Screen screen) {
      Screen screen2 = this.toScreen;
      if (screen2 != null) {
         this.toScreen = null;
         return screen2;
      } else {
         return screen;
      }
   }
}
