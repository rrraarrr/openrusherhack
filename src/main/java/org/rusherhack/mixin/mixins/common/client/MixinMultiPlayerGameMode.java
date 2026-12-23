package org.rusherhack.mixin.mixins.common.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(MultiPlayerGameMode.class)
public class MixinMultiPlayerGameMode {
   @Inject(method = "performUseItemOn", at = @At("HEAD"))
   private void preInteract(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
      MixinHelper.forcePlaceItemHook(player, hand);
   }

   @WrapOperation(
      method = "performUseItemOn",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/ItemStack;useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
         ordinal = 1
      )
   )
   private InteractionResult onBlockPlacePrediction(
      ItemStack stack, UseOnContext useOnContext, Operation<InteractionResult> operation, @Local(argsOnly = true) BlockHitResult hit
   ) {
      InteractionResult interactionResult = (InteractionResult)operation.call(new Object[]{stack, useOnContext});
      MixinHelper.onBlockPlacePacket(useOnContext.getHand(), hit, interactionResult);
      return interactionResult;
   }

   @Inject(
      method = "destroyBlock",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Block;playerWillDestroy(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/level/block/state/BlockState;",
         shift = Shift.AFTER
      )
   )
   private void onDestroyBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.onDestroyBlock(pos, cir);
   }

   @Inject(
      method = "attack",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;ensureHasSentCarriedItem()V", shift = Shift.BEFORE),
      cancellable = true
   )
   private void preAttack(Player player, Entity entity, CallbackInfo ci) {
      MixinHelper.onAttack(player, entity, ci, -1);
   }

   @Inject(method = "attack", at = @At("RETURN"), cancellable = true)
   private void postAttack(Player player, Entity entity, CallbackInfo ci) {
      MixinHelper.onAttack(player, entity, ci, 1);
   }

   @Inject(
      method = "interact",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;ensureHasSentCarriedItem()V", shift = Shift.BEFORE),
      cancellable = true
   )
   private void preInteract(Player player, Entity entity, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
      MixinHelper.onInteract(player, entity, null, hand, cir, -1);
   }

   @Inject(method = "interact", at = @At("RETURN"), cancellable = true)
   private void postInteract(Player player, Entity entity, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
      MixinHelper.onInteract(player, entity, null, hand, cir, 1);
   }

   @Inject(
      method = "interactAt",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;ensureHasSentCarriedItem()V", shift = Shift.BEFORE),
      cancellable = true
   )
   private void preInteractAt(Player player, Entity entity, EntityHitResult hit, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
      MixinHelper.onInteract(player, entity, hit, hand, cir, -1);
   }

   @Inject(method = "interactAt", at = @At("RETURN"), cancellable = true)
   private void postInteractAt(Player player, Entity entity, EntityHitResult hit, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
      MixinHelper.onInteract(player, entity, hit, hand, cir, 1);
   }

   @Inject(method = "startDestroyBlock", at = @At("HEAD"), cancellable = true)
   public void preStartDestroyBlock(BlockPos pos, Direction dir, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.onHitBlock(pos, dir, cir, -1);
   }

   @Inject(method = "startDestroyBlock", at = @At("RETURN"))
   public void postStartDestroyBlock(BlockPos pos, Direction dir, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.onHitBlock(pos, dir, cir, 1);
   }

   @Inject(method = "continueDestroyBlock", at = @At("HEAD"), cancellable = true)
   private void preContinueDestroyBlock(BlockPos pos, Direction dir, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.onDamageBlock(pos, dir, cir, -1);
   }

   @Inject(
      method = "continueDestroyBlock",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/tutorial/Tutorial;onDestroyBlock(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;F)V",
         shift = Shift.BEFORE,
         ordinal = 1
      ),
      locals = LocalCapture.CAPTURE_FAILHARD
   )
   private void onContinueDestroyBlock(BlockPos pos, Direction dir, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.onDamageBlock(pos, dir, cir, 0);
   }

   @Inject(method = "continueDestroyBlock", at = @At("RETURN"))
   private void postContinueDestroyBlock(BlockPos pos, Direction dir, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.onDamageBlock(pos, dir, cir, 1);
   }

   @Inject(method = "stopDestroyBlock", at = @At("HEAD"), cancellable = true)
   private void onStopDestroyBlock(CallbackInfo ci) {
      MixinHelper.onStopDestroyBlock(ci);
   }

   @Inject(method = "releaseUsingItem", at = @At("HEAD"), cancellable = true)
   public void releaseUsingItem(Player player, CallbackInfo ci) {
      MixinHelper.onReleaseUseItem(ci);
   }
}
