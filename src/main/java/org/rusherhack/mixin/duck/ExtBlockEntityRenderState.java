package org.rusherhack.mixin.duck;

import net.minecraft.core.BlockPos;

public interface ExtBlockEntityRenderState {
   void rusherhack$setBlockEntityPos(BlockPos pos);

   float rusherhack$getPartialTick();

   BlockPos rusherhack$getBlockEntityPos();

   void rusherhack$setPartialTick(float f);
}
