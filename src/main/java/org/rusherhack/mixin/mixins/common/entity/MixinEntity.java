package org.rusherhack.mixin.mixins.common.entity;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(Entity.class)
public abstract class MixinEntity {
   @Inject(method = "isNoGravity", at = @At("HEAD"), cancellable = true)
   private void isNoGravity(CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.isNoGravity(Entity.class.cast(this), cir);
   }

   @Shadow
   public abstract int getId();

   @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
   private void onTurn(double d, double d2, CallbackInfo ci) {
      Entity entity = Entity.class.cast(this);
      MixinHelper.onTurn(entity, d, d2, ci);
   }

   @Inject(method = "push(DDD)V", at = @At("HEAD"), cancellable = true)
   private void onPushed(double d, double d2, double d3, CallbackInfo ci) {
      MixinHelper.onEntityPushed(Entity.class.cast(this), d, d2, d3, ci);
   }

   @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true)
   private Vec3 onEntityMove(Vec3 vec) {
      return MixinHelper.onEntityMove(Entity.class.cast(this), vec);
   }

   @Inject(
      method = "move",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;collide(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"),
      locals = LocalCapture.CAPTURE_FAILHARD
   )
   private void preStep(MoverType moverType, Vec3 vec, CallbackInfo ci) {
      MixinHelper.onEntityStep(Entity.class.cast(this), 0.0, -1);
   }

   @Inject(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setPos(Lnet/minecraft/world/phys/Vec3;)V"))
   private void onStep(MoverType moverType, Vec3 vec, CallbackInfo ci, @Local(ordinal = 1) Vec3 vec2) {
      MixinHelper.onEntityStep(Entity.class.cast(this), vec2.y, 0);
   }

   @Inject(
      method = "move",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/ProfilerFiller;pop()V", ordinal = 0),
      locals = LocalCapture.CAPTURE_FAILHARD
   )
   private void postStep(MoverType moverType, Vec3 vec, CallbackInfo ci) {
      MixinHelper.onEntityStep(Entity.class.cast(this), 0.0, 1);
   }

   @Inject(
      method = "move",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Block;updateEntityMovementAfterFallOn(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;)V"
      )
   )
   private void updateEntityAfterFallOn(MoverType moverType, Vec3 vec, CallbackInfo ci, @Local Block block) {
      MixinHelper.onEntityFallOnBlock(Entity.class.cast(this), block);
   }

   @Inject(method = "getSharedFlag", at = @At("HEAD"), cancellable = true)
   private void isFallFlying(int n, CallbackInfoReturnable<Boolean> cir) {
      if (n == 7) {
         MixinHelper.isElytraFlying(LivingEntity.class.cast(this), cir, -1);
      }
   }

   @Inject(method = "getPose", at = @At("RETURN"), cancellable = true)
   private void getEntityPose(CallbackInfoReturnable<Pose> cir) {
      if (((Pose)cir.getReturnValue()).equals(Pose.FALL_FLYING)) {
         CallbackInfoReturnable cir2 = new CallbackInfoReturnable("dummy", true);
         MixinHelper.isElytraFlying(LivingEntity.class.cast(this), cir2, -1);
         if (cir2.getReturnValue() != null && !(Boolean)cir2.getReturnValue()) {
            cir.setReturnValue(Pose.STANDING);
         }
      }
   }

   @Inject(method = "hasPose", at = @At("RETURN"), cancellable = true)
   private void hasElytraFlyPose(Pose pose, CallbackInfoReturnable<Boolean> cir) {
      if (pose == Pose.FALL_FLYING) {
         MixinHelper.isElytraFlying(LivingEntity.class.cast(this), cir, -1);
      }
   }
}
