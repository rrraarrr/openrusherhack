package org.rusherhack.mixin.mixins.common.client.gui.screen;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Screen.class)
public class MixinScreen {
   @Shadow
   @Final
   private List<Renderable> renderables;

   @Inject(
      method = "keyPressed",
      at = @At(
         value = "INVOKE_ASSIGN",
         target = "Lnet/minecraft/client/gui/screens/Screen;createArrowEvent(Lnet/minecraft/client/gui/navigation/ScreenDirection;)Lnet/minecraft/client/gui/navigation/FocusNavigationEvent$ArrowNavigation;"
      ),
      cancellable = true
   )
   private void preStupidArrowKeyShit(KeyEvent keyEvent, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.preStupidArrowKeyShitInScreens(cir);
   }

   @Inject(method = "init(II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init()V", shift = Shift.BEFORE))
   private void preScreenFirstInit(int n, int n2, CallbackInfo ci) {
      MixinHelper.onScreenInit(Screen.class.cast(this), this.renderables, -1, false);
   }

   @Inject(method = "init(II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init()V", shift = Shift.AFTER))
   private void postScreenFirstInit(int n, int n2, CallbackInfo ci) {
      MixinHelper.onScreenInit(Screen.class.cast(this), this.renderables, 1, false);
   }

   @Inject(method = "init(II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;repositionElements()V", shift = Shift.BEFORE))
   private void preRepositionElements1(int n, int n2, CallbackInfo ci) {
      MixinHelper.onScreenInit(Screen.class.cast(this), this.renderables, -1, true);
   }

   @Inject(method = "init(II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;repositionElements()V", shift = Shift.AFTER))
   private void postRepositionElements1(int n, int n2, CallbackInfo ci) {
      MixinHelper.onScreenInit(Screen.class.cast(this), this.renderables, 1, true);
   }

   @Inject(method = "resize", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;repositionElements()V", shift = Shift.BEFORE))
   private void preRepositionElements2(CallbackInfo ci) {
      MixinHelper.onScreenInit(Screen.class.cast(this), this.renderables, -1, true);
   }

   @Inject(method = "resize", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;repositionElements()V", shift = Shift.AFTER))
   private void postRepositionElements2(CallbackInfo ci) {
      MixinHelper.onScreenInit(Screen.class.cast(this), this.renderables, 1, true);
   }

   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void onRenderScreen(GuiGraphics graphics, int n, int n2, float f, CallbackInfo ci) {
      CallbackInfoReturnable cir = new CallbackInfoReturnable("mouseX", true, n);
      CallbackInfoReturnable cir2 = new CallbackInfoReturnable("mouseY", true, n2);
      if (!MixinHelper.onRenderScreen(Screen.class.cast(this), graphics, cir, cir2, f, 0)) {
         ci.cancel();
      }
   }

   @WrapMethod(method = "renderWithTooltipAndSubtitles")
   private void onRenderScreenWithTooltip(GuiGraphics graphics, int n, int n2, float f, Operation<Void> operation) {
      CallbackInfoReturnable cir = new CallbackInfoReturnable("mouseX", true, n);
      CallbackInfoReturnable cir2 = new CallbackInfoReturnable("mouseY", true, n2);
      if (MixinHelper.onRenderScreen(Screen.class.cast(this), graphics, cir, cir2, f, -1)) {
         operation.call(new Object[]{graphics, cir.getReturnValueI(), cir2.getReturnValueI(), f});
         MixinHelper.onRenderScreen(Screen.class.cast(this), graphics, cir, cir2, f, 1);
      }
   }

   @Inject(
      method = "renderBackground",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screens/Screen;renderBlurredBackground(Lnet/minecraft/client/gui/GuiGraphics;)V",
         shift = Shift.BEFORE
      ),
      cancellable = true,
      require = 0
   )
   private void preRenderScreenBackground(GuiGraphics graphics, int n, int n2, float f, CallbackInfo ci) {
      MixinHelper.onRenderScreenBackground(Screen.class.cast(this), graphics, ci);
   }

   @Inject(method = "renderTransparentBackground", at = @At("HEAD"), cancellable = true)
   private void onRenderTransparentBackground(GuiGraphics graphics, CallbackInfo ci) {
      MixinHelper.onRenderScreenBackground(Screen.class.cast(this), graphics, ci);
   }

   @Inject(method = "clickCommandAction", at = @At("HEAD"), cancellable = true)
   private static void onClickCommand(LocalPlayer player, String str, Screen screen, CallbackInfo ci) {
      if (MixinHelper.onClickCommand(str)) {
         ci.cancel();
      }
   }
}
