package org.rusherhack.mixin.mixins.common.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.api.events.render.EventRenderBlockEntity;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityRenderDispatcher.class)
public class MixinBlockEntityRenderDispatcher {
   @Inject(method = "tryExtractRenderState", at = @At("RETURN"))
   private <E extends BlockEntity, S extends BlockEntityRenderState> void tryExtractRenderState(
      E e, float f, @Nullable CrumblingOverlay crumblingOverlay, CallbackInfoReturnable<S> cir
   ) {
      if (cir.getReturnValue() != null) {
         MixinHelper.setBlockEntityRenderStateBlockEntity((BlockEntityRenderState)cir.getReturnValue(), e, f);
      }
   }

   @WrapMethod(method = "submit")
   private void onSubmit(BlockEntityRenderState blockEntityRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, Operation<Void> operation) {
      BlockEntity blockEntity = MixinHelper.getBlockEntityRenderStateBlockEntity(blockEntityRenderState);
      if (blockEntity == null) {
         operation.call(new Object[]{blockEntityRenderState, poseStack, submitNodeCollector, cameraRenderState});
      } else {
         EventRenderBlockEntity event = MixinHelper.onRenderBlockEntity(blockEntity, blockEntityRenderState, poseStack, submitNodeCollector, -1);
         if (!event.isCancelled()) {
            EventRenderBlockEntity event2 = MixinHelper.onRenderBlockEntity(blockEntity, blockEntityRenderState, poseStack, submitNodeCollector, 0);
            if (!event2.isCancelled()) {
               operation.call(new Object[]{blockEntityRenderState, poseStack, event2.getNodeCollector() != null ? event2.getNodeCollector() : submitNodeCollector, cameraRenderState});
               MixinHelper.onRenderBlockEntity(blockEntity, blockEntityRenderState, poseStack, submitNodeCollector, 1);
            }
         }
      }
   }
}
