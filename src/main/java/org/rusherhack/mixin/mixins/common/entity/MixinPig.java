package org.rusherhack.mixin.mixins.common.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Pig.class)
public class MixinPig {
   @Inject(method = "getControllingPassenger", at = @At("HEAD"), cancellable = true)
   public void getControllingPassenger(CallbackInfoReturnable<LivingEntity> cir) {
      MixinHelper.getPigPassenger(Pig.class.cast(this), cir);
   }

   @Inject(method = "getRiddenInput", at = @At("HEAD"), cancellable = true)
   protected void getRiddenInput(Player player, Vec3 vec, CallbackInfoReturnable<Vec3> cir) {
      MixinHelper.getPigInput(Pig.class.cast(this), cir);
   }
}
