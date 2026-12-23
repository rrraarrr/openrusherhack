package org.rusherhack.mixin.mixins.common.render;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.FogRenderer.FogMode;
import org.joml.Vector4f;
import org.rusherhack.client.impl.events.game.render.EventRenderFog;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FogRenderer.class, priority = 500)
public class MixinFogRenderer {
   @Inject(
      method = "setupFog",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/FogRenderer;updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V")
   )
   private void modifyFogDataBeforeSodium(
      Camera camera, int n, DeltaTracker deltaTracker, float f, ClientLevel clientLevel, CallbackInfoReturnable<Vector4f> cir, @Local FogData fogData, @Local Vector4f vector4f
   ) {
      EventRenderFog event = MixinHelper.onSetupFog(
         FogMode.WORLD,
         vector4f.x,
         vector4f.y,
         vector4f.z,
         vector4f.w,
         fogData.environmentalStart,
         fogData.environmentalEnd,
         fogData.renderDistanceStart,
         fogData.renderDistanceEnd,
         fogData.skyEnd,
         fogData.cloudEnd
      );
      vector4f.set(event.getRed(), event.getGreen(), event.getBlue(), event.getAlpha());
      fogData.environmentalStart = event.getEnvironmentalStart();
      fogData.environmentalEnd = event.getEnvironmentalEnd();
      fogData.renderDistanceStart = event.getRenderDistanceStart();
      fogData.renderDistanceEnd = event.getRenderDistanceEnd();
      fogData.skyEnd = event.getSkyEnd();
      fogData.cloudEnd = event.getCloudEnd();
   }
}
