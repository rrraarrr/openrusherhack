package org.rusherhack.mixin.mixins.common.entity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class MixinPlayer {
   @Inject(method = "blockInteractionRange", at = @At("RETURN"), cancellable = true)
   private void getBlockInteractionRange(CallbackInfoReturnable<Double> cir) {
      cir.setReturnValue(MixinHelper.getBlockReach((Double)cir.getReturnValue()));
   }

   @Inject(method = "entityInteractionRange", at = @At("RETURN"), cancellable = true)
   private void getEntityInteractionRange(CallbackInfoReturnable<Double> cir) {
      cir.setReturnValue(MixinHelper.getEntityReach((Double)cir.getReturnValue()));
   }

   @WrapMethod(method = "travel")
   private void travel(Vec3 vec, Operation<Void> operation) {
      Player player = Player.class.cast(this);
      if (!player.equals(Minecraft.getInstance().player)) {
         operation.call(new Object[]{vec});
      } else {
         Vec2 vec2 = player.getRotationVector();
         Vec2 vec22 = MixinHelper.onPlayerTravel(vec2, false, -1);
         player.setXRot(vec22.x);
         player.setYRot(vec22.y);
         operation.call(new Object[]{vec});
         MixinHelper.onPlayerTravel(vec22, false, 1);
         player.setXRot(vec2.x);
         player.setYRot(vec2.y);
      }
   }

   @Inject(method = "isSecondaryUseActive", at = @At("RETURN"), cancellable = true)
   private void isSecondaryUseActive(CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.forcePlaceHook(Player.class.cast(this), cir);
   }

   @Inject(method = "isPushedByFluid", at = @At("HEAD"), cancellable = true)
   private void isPlayerPushedByFluid(CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.isPlayerPushedByFluid(Player.class.cast(this), cir);
   }
}
