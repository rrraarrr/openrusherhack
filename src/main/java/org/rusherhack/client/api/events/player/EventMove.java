package org.rusherhack.client.api.events.player;

import net.minecraft.world.phys.Vec3;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.EventCancellable;

public class EventMove extends EventCancellable {
   private double x;
   private double z;
   private double y;

   public double getX() {
      return this.x;
   }

   public void setY(double d) {
      this.y = d;
   }

   public Vec3 getMotion() {
      return new Vec3(this.x, this.y, this.z);
   }

   public void setX(double d) {
      this.x = d;
   }

   public void setMotion(Vec3 vec) {
      this.setMotion(vec.x, vec.y, vec.z);
   }

   public EventMove(Vec3 vec) {
      this.setMotion(vec);
   }

   public double getZ() {
      return this.z;
   }

   public void setMotion(double d, double d2, double d3) {
      this.x = d;
      this.y = d2;
      this.z = d3;
   }

   public void setZ(double d) {
      this.z = d;
   }

   public double getY() {
      return this.y;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.PRE;
   }
}
