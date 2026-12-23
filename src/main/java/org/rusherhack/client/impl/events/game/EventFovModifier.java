package org.rusherhack.client.impl.events.game;

import org.rusherhack.core.event.type.Event;

public final class EventFovModifier extends Event {
   private final float fovModifier;

   public float getFovModifier() {
      return this.fovModifier;
   }

   public EventFovModifier(float f) {
      this.fovModifier = f;
   }
}
