package org.rusherhack.client.impl.events.game;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.rusherhack.core.event.stage.Stage;

public final class EventBlockContinueDestroy extends EventBlockBase {
   @Override
   public Stage getStage() {
      return super.getStage();
   }

   public EventBlockContinueDestroy(BlockPos pos, Direction dir) {
      super(pos, dir);
   }
}
