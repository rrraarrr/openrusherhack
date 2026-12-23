package org.rusherhack.client.api.events.player;

import net.minecraft.world.phys.Vec2;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.Event;

public final class EventTravel extends Event {
   private float pitch;
   private float yaw;
   private final EventTravel$Action g;

   public Vec2 getRotationVector() {
      return new Vec2(this.pitch, this.yaw);
   }

   public float getYaw() {
      return this.yaw;
   }

   public EventTravel(Vec2 vec2, EventTravel$Action action) {
      this.yaw = vec2.y;
      this.pitch = vec2.x;
      this.g = action;
   }

   public EventTravel$Action getAction() {
      return this.g;
   }

   public void setYaw(float f) {
      this.yaw = f;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.PRE;
   }

   public void setPitch(float f) {
      this.pitch = f;
   }

   public float getPitch() {
      return this.pitch;
   }
}
