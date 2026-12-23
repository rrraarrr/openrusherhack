package org.rusherhack.client.api.events.world;

import net.minecraft.world.entity.Entity;
import org.rusherhack.core.event.type.EventCancellable;

public abstract class EventEntity extends EventCancellable {
   private final Entity entity;

   public EventEntity(Entity entity2) {
      this.entity = entity2;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
