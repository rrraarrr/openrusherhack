package org.rusherhack.client.api.utils.objects;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

public final class PlayerInput$Builder {
   private boolean left;
   private boolean backwards;
   private boolean sneak;
   private boolean right;
   private boolean forward = false;
   private boolean jump;

   public boolean right() {
      return this.right;
   }

   public boolean forward() {
      return this.forward;
   }

   public PlayerInput$Builder forward(boolean flag) {
      this.forward = flag;
      return this;
   }

   public PlayerInput$Builder backwards(boolean flag) {
      this.backwards = flag;
      return this;
   }

   public boolean jump() {
      return this.jump;
   }

   public PlayerInput$Builder sneak(boolean flag) {
      this.sneak = flag;
      return this;
   }

   public PlayerInput build() {
      return new PlayerInput(this.forward, this.backwards, this.left, this.right, this.jump, this.sneak);
   }

   public PlayerInput$Builder right(boolean flag) {
      this.right = flag;
      return this;
   }

   public boolean left() {
      return this.left;
   }

   public boolean sneak() {
      return this.sneak;
   }

   public PlayerInput$Builder jump(boolean flag) {
      this.jump = flag;
      return this;
   }

   public PlayerInput$Builder(Input input) {
      this.backwards = false;
      this.left = false;
      this.right = false;
      this.jump = false;
      this.sneak = false;
      this.forward = input.forward();
      this.backwards = input.backward();
      this.left = input.left();
      this.right = input.right();
      this.jump = input.jump();
      this.sneak = input.shift();
   }

   public boolean backwards() {
      return this.backwards;
   }

   public void release() {
      this.forward(false).backwards(false).left(false).right(false).jump(false).sneak(false);
   }

   public PlayerInput$Builder left(boolean flag) {
      this.left = flag;
      return this;
   }

   public PlayerInput$Builder(LocalPlayer player) {
      this(player.input.keyPresses);
   }

   public PlayerInput$Builder() {
      this.backwards = false;
      this.left = false;
      this.right = false;
      this.jump = false;
      this.sneak = false;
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

   public Vec2 movementVector() {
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
}
