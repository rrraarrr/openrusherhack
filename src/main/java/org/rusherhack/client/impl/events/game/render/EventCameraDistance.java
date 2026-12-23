package org.rusherhack.client.impl.events.game.render;

import net.minecraft.client.Camera;

public final class EventCameraDistance extends EventCameraBase {
   private float distance;

   public EventCameraDistance(Camera camera, float f) {
      super(camera);
      this.distance = f;
   }

   public float getDistance() {
      return this.distance;
   }

   public void setDistance(float f) {
      this.distance = f;
   }
}
