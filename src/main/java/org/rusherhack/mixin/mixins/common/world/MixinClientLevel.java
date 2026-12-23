package org.rusherhack.mixin.mixins.common.world;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.EndFlashState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(ClientLevel.class)
public class MixinClientLevel {
   @Inject(method = "disconnect", at = @At("HEAD"))
   private void onDisconnect(CallbackInfo ci) {
      MixinHelper.onDisconnect(1, ci);
   }

   @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
   private void preAddEntity(Entity entity, CallbackInfo ci) {
      MixinHelper.onEntityAdd(entity.getId(), entity, ci, -1);
   }

   @Inject(method = "addEntity", at = @At("RETURN"), cancellable = true)
   private void postAddEntity(Entity entity, CallbackInfo ci) {
      MixinHelper.onEntityAdd(entity.getId(), entity, ci, 1);
   }

   @Inject(
      method = "removeEntity",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;setRemoved(Lnet/minecraft/world/entity/Entity$RemovalReason;)V",
         shift = Shift.BEFORE
      ),
      cancellable = true,
      locals = LocalCapture.CAPTURE_FAILSOFT
   )
   private void preRemoveEntity(int n, RemovalReason removalReason, CallbackInfo ci, Entity entity) {
      MixinHelper.onEntityRemove(entity, removalReason, ci, -1);
   }

   @Inject(
      method = "removeEntity",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;onClientRemoval()V", shift = Shift.AFTER),
      cancellable = true,
      locals = LocalCapture.CAPTURE_FAILSOFT
   )
   private void postRemoveEntity(int n, RemovalReason removalReason, CallbackInfo ci, Entity entity) {
      MixinHelper.onEntityRemove(entity, removalReason, ci, 1);
   }

   @ModifyReturnValue(method = "endFlashState", at = @At("RETURN"))
   private EndFlashState getEndFlash(EndFlashState endFlashState) {
      return MixinHelper.getEndFlashState(endFlashState);
   }

   @ModifyExpressionValue(
      method = "tick",
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/client/multiplayer/ClientLevel;endFlashState:Lnet/minecraft/client/renderer/EndFlashState;",
         opcode = 180
      )
   )
   private EndFlashState tickEndFlash(EndFlashState endFlashState) {
      return MixinHelper.getEndFlashState(endFlashState);
   }
}
