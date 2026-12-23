package org.rusherhack.client.api.events.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.rusherhack.core.event.type.Event;

public final class EventRenderEntity$State extends Event {
   public final EntityRenderState renderState;
   public final float partialTicks;
   public final Entity entity;

   public EntityRenderState getRenderState() {
      return this.renderState;
   }

   public float getPartialTicks() {
      return this.partialTicks;
   }

   public EventRenderEntity$State(Entity entity2, EntityRenderState entityRenderState, float f) {
      this.entity = entity2;
      this.renderState = entityRenderState;
      this.partialTicks = f;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
