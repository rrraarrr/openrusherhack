package org.rusherhack.mixin.mixins.common.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LocalPlayer.class, priority = 999)
public abstract class MixinLocalPlayer {
   @Shadow
   public ClientInput input;

   @Shadow
   public abstract boolean isCrouching();

   @ModifyExpressionValue(
      method = "handlePortalTransitionEffect",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;isAllowedInPortal()Z"),
      require = 0
   )
   private boolean isPauseScreen(boolean flag) {
      return MixinHelper.isUsingPortalGui() ? true : flag;
   }

   @Inject(method = "isControlledCamera", at = @At("HEAD"), cancellable = true)
   private void isPlayerControllingCamera(CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.isPlayerControllingCamera(LocalPlayer.class.cast(this), cir);
   }

   @ModifyExpressionValue(method = "canStartSprinting", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isFallFlying()Z"))
   private boolean canStartSprintingElytraFlyingCheck(boolean flag) {
      return MixinHelper.canStartSprintingWhileElytraFlying(false) ? false : flag;
   }

   @ModifyExpressionValue(
      method = "canStartSprinting",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSlowDueToUsingItem()Z")
   )
   private boolean shouldStopSprintingElytraFlyingCheck2(boolean flag) {
      return MixinHelper.canStartSprintingWhileElytraFlying(false) ? false : flag;
   }

   @Inject(method = "isUsingItem", at = @At("RETURN"), cancellable = true)
   private void isUsingItem(CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.multiTaskHook(0, cir);
      MixinHelper.noSlowHook(0, cir);
   }

   @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;canStartSprinting()Z", shift = Shift.BEFORE))
   private void preStartSprint(CallbackInfo ci) {
      MixinHelper.noSlowHook(-1, ci);
   }

   @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;canStartSprinting()Z", shift = Shift.AFTER))
   private void postStartSprint(CallbackInfo ci) {
      MixinHelper.noSlowHook(1, ci);
   }

   @ModifyExpressionValue(method = "modifyInput", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
   private boolean isUsingItem(boolean flag) {
      return MixinHelper.isUsingNoSlowItems() ? false : flag;
   }

   @ModifyExpressionValue(method = "modifyInput", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isMovingSlowly()Z"))
   private boolean isMovingSlowly(boolean flag) {
      return MixinHelper.isUsingNoSlowSneak() && this.isCrouching() ? false : flag;
   }

   @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;tick()V", shift = Shift.BEFORE))
   private void onTick(CallbackInfo ci) {
      MixinHelper.onTick(0);
   }

   @Inject(
      method = "tick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isPassenger()Z", shift = Shift.BEFORE),
      cancellable = true
   )
   private void preTick(CallbackInfo ci) {
      MixinHelper.onPlayerTick(LocalPlayer.class.cast(this), -1, ci);
   }

   @Inject(
      method = "tick",
      at = @At(value = "INVOKE", target = "net/minecraft/client/player/LocalPlayer.sendPosition()V", shift = Shift.BY, by = 2),
      cancellable = true
   )
   private void postTick(CallbackInfo ci) {
      MixinHelper.onPlayerTick(LocalPlayer.class.cast(this), 1, ci);
   }

   @Inject(method = "moveTowardsClosestSpace", at = @At("HEAD"), cancellable = true)
   private void onPushOutOfBlocks(double d, double d2, CallbackInfo ci) {
      MixinHelper.onPushOutOfBlocks(LocalPlayer.class.cast(this), ci);
   }

   @WrapMethod(method = "move")
   private void onMove(MoverType moverType, Vec3 vec, Operation<Void> operation) {
      LocalPlayer player = LocalPlayer.class.cast(this);
      Vec3 vec2 = MixinHelper.onPlayerMove(player, vec, -1);
      operation.call(new Object[]{moverType, vec2});
      MixinHelper.onPlayerMove(player, vec2, 1);
   }

   @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/ClientInput;tick()V"))
   private void postInputTick(ClientInput clientInput, Operation<Void> operation) {
      operation.call(new Object[]{clientInput});
      MixinHelper.onInputTick(this.input, 1);
   }
}
