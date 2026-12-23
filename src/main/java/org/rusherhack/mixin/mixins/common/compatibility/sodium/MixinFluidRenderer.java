package org.rusherhack.mixin.mixins.common.compatibility.sodium;

import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildBuffers;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.TranslucentGeometryCollector;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.fabric.render.FluidRendererImpl", remap = false)
public class MixinFluidRenderer {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
   private void render(
      LevelSlice levelSlice,
      BlockState state,
      FluidState fluidState,
      BlockPos pos,
      BlockPos pos2,
      TranslucentGeometryCollector translucentGeometryCollector,
      ChunkBuildBuffers chunkBuildBuffers,
      CallbackInfo ci
   ) {
      MixinHelper.onRenderBlock(state, ci);
   }
}
