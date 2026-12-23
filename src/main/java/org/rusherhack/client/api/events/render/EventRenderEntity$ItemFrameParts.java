package org.rusherhack.client.api.events.render;

import org.rusherhack.core.event.type.EventCancellable;

public final class EventRenderEntity$ItemFrameParts extends EventCancellable {
   private final EventRenderEntity$ItemFrameParts$Part part;

   public EventRenderEntity$ItemFrameParts(EventRenderEntity$ItemFrameParts$Part part2) {
      this.part = part2;
   }

   public EventRenderEntity$ItemFrameParts$Part getPart() {
      return this.part;
   }
}
