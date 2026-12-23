package org.rusherhack.client.api.events.client.input;

import org.rusherhack.core.event.type.EventCancellable;

public abstract class EventMouse extends EventCancellable {
   private final double mouseX;
   private final double mouseY;

   public double getMouseY() {
      return this.mouseY;
   }

   public double getMouseX() {
      return this.mouseX;
   }

   public EventMouse(double d, double d2) {
      this.mouseX = d;
      this.mouseY = d2;
   }
}
