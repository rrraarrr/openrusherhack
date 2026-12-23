package org.rusherhack.mixin.mixins.common.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public class MixinLevel {
   @Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
   private void getRainLevel(float f, CallbackInfoReturnable<Float> cir) {
      MixinHelper.getWeatherLevel(cir, 0);
   }

   @Inject(method = "getThunderLevel", at = @At("HEAD"), cancellable = true)
   private void getThunderLevel(float f, CallbackInfoReturnable<Float> cir) {
      MixinHelper.getWeatherLevel(cir, 1);
   }

   @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("HEAD"), cancellable = true)
   private void preBlockChange(BlockPos pos, BlockState state, int n, int n2, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.onBlockChange(pos, state, n, cir, -1);
   }

   @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("RETURN"), cancellable = true)
   private void postBlockChange(BlockPos pos, BlockState state, int n, int n2, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.onBlockChange(pos, state, n, cir, 1);
   }
}
