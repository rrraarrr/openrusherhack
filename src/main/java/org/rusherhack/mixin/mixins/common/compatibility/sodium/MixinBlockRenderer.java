package org.rusherhack.mixin.mixins.common.compatibility.sodium;

import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer", remap = false)
public class MixinBlockRenderer {
   @Inject(method = "renderModel", at = @At("HEAD"), cancellable = true, require = 0)
   private void renderModel(BlockStateModel blockStateModel, BlockState state, BlockPos pos, BlockPos pos2, CallbackInfo ci) {
      MixinHelper.onRenderBlock(state, ci);
   }
}
