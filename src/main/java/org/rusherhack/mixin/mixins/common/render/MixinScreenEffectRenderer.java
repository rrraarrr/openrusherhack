package org.rusherhack.mixin.mixins.common.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class MixinScreenEffectRenderer {
   @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
   private void preRenderItemActivationAnimation(PoseStack poseStack, float f, SubmitNodeCollector submitNodeCollector, CallbackInfo ci) {
      MixinHelper.onRenderEffect(ci, 0);
   }

   @Inject(method = "renderTex", at = @At("HEAD"), cancellable = true)
   private static void preRenderTex(TextureAtlasSprite textureAtlasSprite, PoseStack poseStack, MultiBufferSource multiBufferSource, CallbackInfo ci) {
      MixinHelper.onRenderOverlay(ci, 2);
   }

   @Inject(method = "renderWater", at = @At("HEAD"), cancellable = true)
   private static void preRenderWater(Minecraft minecraft, PoseStack poseStack, MultiBufferSource multiBufferSource, CallbackInfo ci) {
      MixinHelper.onRenderOverlay(ci, 2);
   }

   @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
   private static void preRenderFire(PoseStack poseStack, MultiBufferSource multiBufferSource, TextureAtlasSprite textureAtlasSprite, CallbackInfo ci) {
      MixinHelper.onRenderOverlay(ci, 2);
   }
}
