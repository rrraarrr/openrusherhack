package org.rusherhack.mixin.mixins.common.world.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public class MixinBlock {
   @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
   private static void shouldRenderFace(BlockState state, BlockState state2, Direction dir, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.shouldRenderBlockFace(state, cir);
   }

   @Inject(method = "getFriction", at = @At("RETURN"), cancellable = true)
   private void getBlockFriction(CallbackInfoReturnable<Float> cir) {
      MixinHelper.getBlockFriction(Block.class.cast(this), cir);
   }

   @Inject(method = "getSpeedFactor", at = @At("RETURN"), cancellable = true)
   private void getBlockSpeedFactor(CallbackInfoReturnable<Float> cir) {
      MixinHelper.getBlockSpeedFactor(Block.class.cast(this), cir);
   }
}
