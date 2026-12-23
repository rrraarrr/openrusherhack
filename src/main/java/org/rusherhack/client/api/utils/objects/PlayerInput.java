package org.rusherhack.client.api.utils.objects;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

public record PlayerInput(boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6) {
   public boolean right() {
      return this.flag4;
   }

   public float y() {
      float f = 0.0F;
      if (this.forward()) {
         f++;
      }

      if (this.backwards()) {
         f--;
      }

      return f;
   }

   public boolean backwards() {
      return this.flag2;
   }

   public boolean forward() {
      return this.flag;
   }

   public Vec2 horizontalVector() {
      return new Vec2(this.x(), this.y());
   }

   public float x() {
      float f = 0.0F;
      if (this.left()) {
         f++;
      }

      if (this.right()) {
         f--;
      }

      return f;
   }

   public PlayerInput(Input input) {
      this(input.forward(), input.backward(), input.left(), input.right(), input.jump(), input.shift());
   }

   public boolean left() {
      return this.flag3;
   }

   public boolean sneaking() {
      return this.flag6;
   }

   public boolean jumping() {
      return this.flag5;
   }

   public PlayerInput(LocalPlayer player) {
      this(player.input.keyPresses);
   }

   public boolean hasHorizontalInput() {
      if (this.x() == 0.0F && this.y() == 0.0F) {
         return false;
      }

      return true;
   }
}
