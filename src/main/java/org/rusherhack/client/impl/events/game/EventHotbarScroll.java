package org.rusherhack.client.impl.events.game;

import org.rusherhack.core.event.type.EventCancellable;

public final class EventHotbarScroll extends EventCancellable {
   public final double scrollDelta;

   public EventHotbarScroll(double d) {
      this.scrollDelta = d;
   }

   public double getScrollDelta() {
      return this.scrollDelta;
   }
}
