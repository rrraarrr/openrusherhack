package org.rusherhack.mixin.mixins.common.world.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public class MixinBlockItem {
   @Inject(method = "placeBlock", at = @At("HEAD"), cancellable = true)
   private void onPlaceBlock(BlockPlaceContext blockPlaceContext, BlockState state, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.onPlaceBlock(blockPlaceContext, state, cir);
   }
}
