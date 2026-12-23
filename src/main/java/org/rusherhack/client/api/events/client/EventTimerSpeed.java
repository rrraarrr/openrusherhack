package org.rusherhack.client.api.events.client;

import org.rusherhack.core.event.type.Event;

public final class EventTimerSpeed extends Event {
   private boolean overrideTimer = false;
   private float speed;

   public float getSpeed() {
      return this.speed;
   }

   public boolean shouldOverrideTimer() {
      return this.overrideTimer;
   }

   public void setOverrideTimer(boolean flag) {
      this.overrideTimer = flag;
   }

   public void setSpeed(float f) {
      this.speed = f;
   }

   public EventTimerSpeed(float f) {
      this.speed = f;
   }
}
