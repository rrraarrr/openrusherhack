package org.rusherhack.client.impl.events.game;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.rusherhack.core.event.stage.Stage;

public final class EventBlockAttack extends EventBlockBase {
   public EventBlockAttack(BlockPos pos, Direction dir) {
      super(pos, dir);
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.PRE;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }
}
