package org.rusherhack.client.api.events.player;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventPlayerUpdate extends EventCancellable {
   private double x;
   private float yaw;
   private double z;
   private boolean horizontalCollision;
   private final LocalPlayer localPlayer;
   private float pitch;
   private boolean onGround;
   private double y;

   public double getZ() {
      return this.z;
   }

   public void setOnGround(boolean flag) {
      this.onGround = flag;
   }

   public void setZ(double d) {
      this.z = d;
   }

   public void setHorizontalCollision(boolean flag) {
      this.horizontalCollision = flag;
   }

   public float getPitch() {
      return this.pitch;
   }

   public void setYaw(float f) {
      this.yaw = f;
   }

   public void setY(double d) {
      this.y = d;
   }

   public float getYaw() {
      return this.yaw;
   }

   public double getX() {
      return this.x;
   }

   public void setPitch(float f) {
      this.pitch = f;
   }

   public EventPlayerUpdate(LocalPlayer player) {
      this.localPlayer = player;
      Vec3 vec = player.position();
      this.yaw = player.getYRot();
      this.pitch = player.getXRot();
      this.x = vec.x;
      this.y = vec.y;
      this.z = vec.z;
      this.onGround = player.onGround();
      this.horizontalCollision = player.horizontalCollision;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }

   public boolean isOnGround() {
      return this.onGround;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.PRE;
   }

   public LocalPlayer getPlayer() {
      return this.localPlayer;
   }

   public void setX(double d) {
      this.x = d;
   }

   public double getY() {
      return this.y;
   }

   public boolean getHorizontalCollision() {
      return this.horizontalCollision;
   }
}
