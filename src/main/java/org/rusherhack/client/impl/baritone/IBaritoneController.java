package org.rusherhack.client.impl.baritone;

import net.minecraft.core.BlockPos;

public interface IBaritoneController {
   default void setAssumeStep(boolean flag) {
   }

   default void pathTo(double d, double d2, double d3) {
   }

   default void pathTo(BlockPos pos) {
   }

   default void executeBaritoneCommand(String str) {
   }

   default void setAssumeWalkOnLiquid(boolean flag) {
   }

   default boolean isPathing() {
      return false;
   }

   default void setAssumeExternalAutoTool(boolean flag) {
   }
}
