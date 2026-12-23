package org.rusherhack.client.impl.events.game;

import net.minecraft.core.BlockPos;

public final class EventDestroyBlock extends EventBlockBase {
   @Override
   public void setCancelled(boolean flag) {
      throw new UnsupportedOperationException("Not yet implemented");
   }

   public EventDestroyBlock(BlockPos pos) {
      super(pos, null);
   }
}
