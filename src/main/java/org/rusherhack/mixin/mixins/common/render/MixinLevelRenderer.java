package org.rusherhack.mixin.mixins.common.render;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.culling.Frustum;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class MixinLevelRenderer {
   @Unique
   private static final boolean DEBUG_3D = System.getProperty("rusherhack.debug.render_3d", "false").equalsIgnoreCase("true");
   @Shadow
   @Final
   private LevelTargetBundle targets;

   @Shadow
   protected abstract void checkPoseStack(PoseStack poseStack);

   @Inject(
      method = "renderLevel",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/LevelRenderer;addLateDebugPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/renderer/state/CameraRenderState;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Matrix4f;)V",
         shift = Shift.AFTER
      )
   )
   private void postRenderLevel(
      GraphicsResourceAllocator graphicsResourceAllocator,
      DeltaTracker deltaTracker,
      boolean flag,
      Camera camera,
      Matrix4f matrix4f,
      Matrix4f matrix4f2,
      Matrix4f matrix4f3,
      GpuBufferSlice gpuBufferSlice,
      Vector4f vector4f,
      boolean flag2,
      CallbackInfo ci,
      @Local Frustum frustum,
      @Local FrameGraphBuilder frameGraphBuilder
   ) {
      MixinHelper.updateMatrices(camera, matrix4f, matrix4f2, matrix4f3, frustum);
      if (!DEBUG_3D) {
         FramePass framePass = frameGraphBuilder.addPass("rusherhack_3d");
         this.targets.main = framePass.readsAndWrites(this.targets.main);
         ResourceHandle resourceHandle = this.targets.main;
         framePass.executes(() -> {
            PoseStack poseStack = new PoseStack();
            MixinHelper.onRender3D(poseStack, deltaTracker.getGameTimeDeltaPartialTick(false), 0);
            this.checkPoseStack(poseStack);
         });
      }
   }

   @WrapOperation(method = "extractVisibleEntities", constant = @Constant(classValue = LocalPlayer.class), require = 0)
   private boolean isCameraEntityInstanceOfLocalPlayer(Object obj, Operation<Boolean> operation) {
      return (Boolean)operation.call(new Object[]{MixinHelper.getCameraEntity(obj)});
   }

   @ModifyExpressionValue(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z"))
   private boolean isSpectator(boolean flag) {
      return MixinHelper.isSpectator(flag);
   }
}
