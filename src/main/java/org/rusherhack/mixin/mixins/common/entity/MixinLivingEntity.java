package org.rusherhack.mixin.mixins.common.entity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value = LivingEntity.class, priority = 999)
public class MixinLivingEntity {
   @Unique
   private ItemStack rh_useItem;

   @Inject(method = "getCurrentSwingDuration", at = @At("RETURN"), cancellable = true)
   private void getSwingSpeed(CallbackInfoReturnable<Integer> cir) {
      MixinHelper.getSwingSpeed(LivingEntity.class.cast(this), cir);
   }

   @Inject(
      method = "completeUsingItem",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;",
         shift = Shift.BEFORE
      )
   )
   private void onCompleteUsingItemPre(CallbackInfo ci) {
      LivingEntity living = LivingEntity.class.cast(this);
      this.rh_useItem = living.getUseItem();
      MixinHelper.onCompleteUsingItem(living, this.rh_useItem, -1);
   }

   @Inject(
      method = "completeUsingItem",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;",
         shift = Shift.AFTER
      )
   )
   private void onCompleteUsingItemOn(CallbackInfo ci) {
      MixinHelper.onCompleteUsingItem(LivingEntity.class.cast(this), this.rh_useItem, 0);
   }

   @Inject(method = "completeUsingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;stopUsingItem()V", shift = Shift.AFTER))
   private void onCompleteUsingItemPost(CallbackInfo ci) {
      MixinHelper.onCompleteUsingItem(LivingEntity.class.cast(this), this.rh_useItem, 1);
   }

   @Inject(method = "isFallFlying", at = @At("RETURN"), cancellable = true)
   private void isFallFlying(CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.isElytraFlying(LivingEntity.class.cast(this), cir, 0);
   }

   @WrapMethod(method = "jumpFromGround")
   private void onJumpFromGround(Operation<Void> operation) {
      LivingEntity living = LivingEntity.class.cast(this);
      if (!living.equals(Minecraft.getInstance().player)) {
         operation.call(new Object[0]);
      } else {
         Vec2 vec2 = living.getRotationVector();
         Vec2 vec22 = MixinHelper.onPlayerTravel(vec2, true, -1);
         living.setXRot(vec22.x);
         living.setYRot(vec22.y);
         operation.call(new Object[0]);
         MixinHelper.onPlayerTravel(vec22, true, 1);
         living.setXRot(vec2.x);
         living.setYRot(vec2.y);
      }
   }

   @Inject(method = "spawnItemParticles", at = @At("HEAD"), cancellable = true)
   private void spawnItemParticles(ItemStack stack, int n, CallbackInfo ci) {
      MixinHelper.spawnItemParticles(stack, ci);
   }

   @ModifyArgs(
      method = "checkAutoSpinAttack",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;scale(D)Lnet/minecraft/world/phys/Vec3;"),
      require = 0
   )
   private void modifyTridentCollision(Args args) {
      MixinHelper.modifyTridentCollision(args, LivingEntity.class.cast(this));
   }

   @Inject(method = "maxUpStep", at = @At("RETURN"), cancellable = true)
   private void onMaxUpStep(CallbackInfoReturnable<Float> cir) {
      MixinHelper.getEntityStepHeight(LivingEntity.class.cast(this), cir);
   }
}
