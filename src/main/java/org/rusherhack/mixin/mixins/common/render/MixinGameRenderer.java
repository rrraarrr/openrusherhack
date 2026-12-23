package org.rusherhack.mixin.mixins.common.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class MixinGameRenderer {
   @Shadow
   @Final
   private Minecraft minecraft;
   @Shadow
   @Final
   private Camera mainCamera;
   @Shadow
   @Final
   private LightTexture lightTexture;

   @Inject(method = "pick(F)V", at = @At("RETURN"))
   private void updateHitResult(float f, CallbackInfo ci) {
      MixinHelper.onUpdateHitResult(f);
   }

   @Redirect(
      method = "pick(F)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getCameraEntity()Lnet/minecraft/world/entity/Entity;"),
      require = 0
   )
   private Entity getCameraEntity(Minecraft minecraft2) {
      return MixinHelper.getCameraEntityForPick(minecraft2);
   }

   @Inject(
      method = "render",
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/client/Minecraft;level:Lnet/minecraft/client/multiplayer/ClientLevel;",
         ordinal = 3,
         shift = Shift.BEFORE
      )
   )
   private void onPreRender2D(DeltaTracker deltaTracker, boolean flag, CallbackInfo ci, @Local GuiGraphics graphics) {
      MixinHelper.onRender2D(graphics, deltaTracker.getGameTimeDeltaPartialTick(false), -1);
   }

   @Inject(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/render/GuiRenderer;render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V",
         shift = Shift.BEFORE
      )
   )
   private void onPostRender2D(DeltaTracker deltaTracker, boolean flag, CallbackInfo ci, @Local GuiGraphics graphics) {
      MixinHelper.onRender2D(graphics, deltaTracker.getGameTimeDeltaPartialTick(false), 1);
   }

   @WrapOperation(
      method = "updateCamera",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setup(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;ZZF)V")
   )
   private void onCameraSetup(Camera camera, Level level, Entity entity, boolean flag, boolean flag2, float f, Operation<Void> operation) {
      MixinHelper.onCameraSetup(this.mainCamera, this.minecraft.getCameraEntity(), -1);
      operation.call(new Object[]{camera, level, entity, flag, flag2, f});
      MixinHelper.onCameraSetup(this.mainCamera, this.minecraft.getCameraEntity(), 1);
   }

   @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
   private void getFov(Camera camera, float f, boolean flag, CallbackInfoReturnable<Float> cir) {
      MixinHelper.getCameraFov(camera, f, flag, cir);
   }

   @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
   private void bobHurt(PoseStack poseStack, float f, CallbackInfo ci) {
      MixinHelper.onViewTransform(ci, 2);
   }

   @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
   private void bobView(PoseStack poseStack, float f, CallbackInfo ci) {
      MixinHelper.onViewTransform(ci, 1);
   }

   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V", shift = Shift.BEFORE))
   private void postRender3D(DeltaTracker deltaTracker, boolean flag, CallbackInfo ci) {
      MixinHelper.onRender3D(new PoseStack(), deltaTracker.getGameTimeDeltaPartialTick(false), 1);
   }

   @WrapMethod(method = "renderLevel")
   private void onRenderLevel(DeltaTracker deltaTracker, Operation<Void> operation) {
      MixinHelper.onRenderLevel(deltaTracker, this.lightTexture, operation);
   }
}
