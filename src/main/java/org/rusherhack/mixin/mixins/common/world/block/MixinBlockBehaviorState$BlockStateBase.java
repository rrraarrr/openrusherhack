package org.rusherhack.mixin.mixins.common.world.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockStateBase.class)
public abstract class MixinBlockBehaviorState$BlockStateBase {
   @Inject(method = "getShadeBrightness", at = @At("HEAD"), cancellable = true)
   private void getShadeBrightness(BlockGetter blockGetter, BlockPos pos, CallbackInfoReturnable<Float> cir) {
      MixinHelper.getBlockShadeBrightness(cir);
   }

   @Inject(method = "canOcclude", at = @At("HEAD"), cancellable = true)
   private void canOcclude(CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.canOccludeBlock(cir);
   }

   @Shadow
   protected abstract BlockState asState();

   @Inject(
      method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
      at = @At("RETURN"),
      cancellable = true
   )
   private void getBlockCollisionShape(BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext, CallbackInfoReturnable<VoxelShape> cir) {
      MixinHelper.getBlockCollisionShape(pos, this.asState(), collisionContext, cir);
   }
}
