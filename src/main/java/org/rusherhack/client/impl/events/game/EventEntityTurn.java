package org.rusherhack.client.impl.events.game;

import net.minecraft.world.entity.Entity;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventEntityTurn extends EventCancellable {
   private final double xRot;
   private final double yRot;
   private final Entity entity;

   public Entity getEntity() {
      return this.entity;
   }

   public double getYRot() {
      return this.yRot;
   }

   public double getXRot() {
      return this.xRot;
   }

   public EventEntityTurn(Entity entity2, double d, double d2) {
      this.entity = entity2;
      this.yRot = d;
      this.xRot = d2;
   }
}
