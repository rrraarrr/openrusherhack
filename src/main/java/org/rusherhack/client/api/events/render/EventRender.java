package org.rusherhack.client.api.events.render;

import org.rusherhack.core.event.type.Event;

public abstract class EventRender extends Event {
   private final float partialTicks;

   public float getPartialTicks() {
      return this.partialTicks;
   }

   public EventRender(float f) {
      this.partialTicks = f;
   }
}
