package org.rusherhack.client.impl.events.game;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.rusherhack.core.event.stage.Stage;

public final class EventBlockUpdate extends EventBlockBase {
   private final int flag;
   private final BlockState blockState;

   public int getN() {
      return this.flag;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.PRE;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }

   public EventBlockUpdate(BlockPos pos, BlockState state, int n2) {
      super(pos, null);
      this.blockState = state;
      this.flag = n2;
   }

   public BlockState getBlockState() {
      return this.blockState;
   }
}
