package org.rusherhack.client.api.events.player;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class EventMove$Mount extends EventMove {
   private final Entity entity;

   public EventMove$Mount(Entity entity2, Vec3 vec) {
      super(vec);
      this.entity = entity2;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
