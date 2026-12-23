package org.rusherhack.mixin.mixins.common.render;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class MixinCamera {
   @Inject(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setPosition(DDD)V", ordinal = 0, shift = Shift.AFTER))
   private void onCameraSetup(Level level, Entity entity, boolean flag, boolean flag2, float f, CallbackInfo ci) {
      MixinHelper.onCameraSetup(Camera.class.cast(this), entity, 0);
   }

   @Inject(method = "getMaxZoom", at = @At("RETURN"), cancellable = true)
   private void onGetMaxZoom(float f, CallbackInfoReturnable<Float> cir) {
      MixinHelper.getCameraDistance(Camera.class.cast(this), cir);
   }
}
