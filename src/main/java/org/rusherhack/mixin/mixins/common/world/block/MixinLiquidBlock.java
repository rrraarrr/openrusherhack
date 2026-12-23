package org.rusherhack.mixin.mixins.common.world.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LiquidBlock.class)
public class MixinLiquidBlock {
   @Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
   private void getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext, CallbackInfoReturnable<VoxelShape> cir) {
      MixinHelper.getLiquidBlockShape(state, blockGetter, pos, collisionContext, cir);
   }
}
