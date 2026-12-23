package org.rusherhack.client.api.events.render;

import net.minecraft.world.entity.Entity;
import org.rusherhack.core.event.type.Event;

public final class EventRenderEntity$Nametag$Check extends Event {
   private final Entity entity;
   private boolean shouldShowName;

   public boolean shouldShowName() {
      return this.shouldShowName;
   }

   public EventRenderEntity$Nametag$Check(Entity entity2, boolean flag) {
      this.entity = entity2;
      this.shouldShowName = flag;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public void setShouldShowName(boolean flag) {
      this.shouldShowName = flag;
   }
}
