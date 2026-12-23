package org.rusherhack.client.api.events.client.input;

import org.rusherhack.client.api.utils.InputUtils;

public final class EventMouse$Scroll extends EventMouse {
   private final double scrollDeltaX;
   private final double scrollDeltaY;

   public double getScrollDeltaX() {
      return this.scrollDeltaX;
   }

   public EventMouse$Scroll(double d, double d2) {
      super(InputUtils.getMouseX(), InputUtils.getMouseY());
      this.scrollDeltaX = d;
      this.scrollDeltaY = d2;
   }

   public double getScrollDeltaY() {
      return this.scrollDeltaY;
   }
}
