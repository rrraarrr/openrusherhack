package org.rusherhack.client.api.events.player;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

public final class EventMove$FallOnBlock extends EventMove {
   private final Block block;

   public Block getBlock() {
      return this.block;
   }

   public EventMove$FallOnBlock(Block block2, Vec3 vec) {
      super(vec);
      this.block = block2;
   }
}
