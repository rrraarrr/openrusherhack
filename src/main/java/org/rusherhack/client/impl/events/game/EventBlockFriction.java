package org.rusherhack.client.impl.events.game;

import net.minecraft.world.level.block.Block;
import org.rusherhack.core.event.type.Event;

public final class EventBlockFriction extends Event {
   private float friction;
   private final Block block;

   public EventBlockFriction(Block block2, float f) {
      this.block = block2;
      this.friction = f;
   }

   public void setFriction(float f) {
      this.friction = f;
   }

   public Block getBlock() {
      return this.block;
   }

   public float getFriction() {
      return this.friction;
   }
}
