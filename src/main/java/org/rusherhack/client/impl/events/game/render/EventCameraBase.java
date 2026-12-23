package org.rusherhack.client.impl.events.game.render;

import net.minecraft.client.Camera;
import org.rusherhack.core.event.type.Event;

public abstract class EventCameraBase extends Event {
   private final Camera camera;

   public EventCameraBase(Camera camera2) {
      this.camera = camera2;
   }

   public Camera getCamera() {
      return this.camera;
   }
}
