package org.rusherhack.mixin.mixins.common.render;

import net.minecraft.client.renderer.LightTexture;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightTexture.class)
public class MixinLightTexture {
   @ModifyArg(
      method = "updateLightTexture",
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putVec3(Lorg/joml/Vector3fc;)Lcom/mojang/blaze3d/buffers/Std140Builder;",
         ordinal = 0
      )
   )
   private Vector3fc onGetLightmapColor(Vector3fc vector3fc) {
      Vector3f vector3f = new Vector3f(vector3fc);
      MixinHelper.onUpdateLightmapTexture(vector3f);
      return vector3f;
   }

   @ModifyArg(
      method = "updateLightTexture",
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putVec3(Lorg/joml/Vector3fc;)Lcom/mojang/blaze3d/buffers/Std140Builder;",
         ordinal = 1
      )
   )
   private Vector3fc onGetAmbientLightmapColor(Vector3fc vector3fc) {
      Vector3f vector3f = new Vector3f(vector3fc);
      MixinHelper.onUpdateLightmapTexture(vector3f);
      return vector3f;
   }

   @ModifyArg(
      method = "updateLightTexture",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;", ordinal = 0)
   )
   private float getAmbientLightFactor(float f) {
      return MixinHelper.getLightmapBrightness(f);
   }

   @Inject(method = "getBrightness(FI)F", at = @At("RETURN"), cancellable = true)
   private static void getBrightness(float f, int n, CallbackInfoReturnable<Float> cir) {
      cir.setReturnValue(MixinHelper.getLightmapBrightness(cir.getReturnValueF()));
   }
}
