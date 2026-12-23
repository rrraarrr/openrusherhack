package org.rusherhack.mixin.mixins.common.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FireworkRocketEntity.class)
public class MixinFireworkRocketEntity {
   @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isFallFlying()Z"))
   private boolean isFallFlying(LivingEntity living, Operation<Boolean> operation) {
      return living.equals(Minecraft.getInstance().player) && MixinHelper.stopFireworkBoost() ? false : (Boolean)operation.call(new Object[]{living});
   }

   @WrapOperation(
      method = "tick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getLookAngle()Lnet/minecraft/world/phys/Vec3;")
   )
   private Vec3 getPlayerLookAngle(LivingEntity living, Operation<Vec3> operation) {
      if (!living.equals(Minecraft.getInstance().player)) {
         return (Vec3)operation.call(new Object[]{living});
      }

      Vec2 vec2 = living.getRotationVector();
      Vec2 vec22 = MixinHelper.onPlayerTravel(vec2, false, -1);
      living.setXRot(vec22.x);
      living.setYRot(vec22.y);
      Vec3 vec = (Vec3)operation.call(new Object[]{living});
      MixinHelper.onPlayerTravel(vec22, false, 1);
      living.setXRot(vec2.x);
      living.setYRot(vec2.y);
      return vec;
   }
}
