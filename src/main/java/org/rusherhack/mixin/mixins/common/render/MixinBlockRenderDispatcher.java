package org.rusherhack.mixin.mixins.common.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockRenderDispatcher.class)
public class MixinBlockRenderDispatcher {
   @Inject(method = "renderBatched", at = @At("HEAD"), cancellable = true)
   private void renderBatched(
      BlockState state, BlockPos pos, BlockAndTintGetter blockAndTintGetter, PoseStack poseStack, VertexConsumer consumer, boolean flag, List<BlockModelPart> list, CallbackInfo ci
   ) {
      MixinHelper.onRenderBlock(state, ci);
   }

   @Inject(method = "renderLiquid", at = @At("HEAD"), cancellable = true)
   private void renderLiquid(BlockPos pos, BlockAndTintGetter blockAndTintGetter, VertexConsumer consumer, BlockState state, FluidState fluidState, CallbackInfo ci) {
      MixinHelper.onRenderBlock(state, ci);
   }
}
