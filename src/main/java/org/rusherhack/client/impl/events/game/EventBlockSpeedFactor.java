package org.rusherhack.client.impl.events.game;

import net.minecraft.world.level.block.Block;
import org.rusherhack.core.event.type.Event;

public final class EventBlockSpeedFactor extends Event {
   private final Block block;
   private float speedFactor;

   public void setSpeedFactor(float f) {
      this.speedFactor = f;
   }

   public Block getBlock() {
      return this.block;
   }

   public EventBlockSpeedFactor(Block block2, float f) {
      this.block = block2;
      this.speedFactor = f;
   }

   public float getSpeedFactor() {
      return this.speedFactor;
   }
}
