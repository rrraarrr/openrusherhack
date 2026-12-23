package org.rusherhack.client.api.utils;

import net.minecraft.world.entity.player.Input;

public final class InputBuilder {
   private boolean sprint;
   private boolean shift;
   private boolean forward;
   private boolean left;
   private boolean backward;
   private boolean jump;
   private boolean right;

   public InputBuilder shift(boolean flag) {
      this.shift = flag;
      return this;
   }

   public InputBuilder backward(boolean flag) {
      this.backward = flag;
      return this;
   }

   public InputBuilder jump(boolean flag) {
      this.jump = flag;
      return this;
   }

   public InputBuilder(Input input) {
      this.forward = input.forward();
      this.backward = input.backward();
      this.left = input.left();
      this.right = input.right();
      this.jump = input.jump();
      this.shift = input.shift();
      this.sprint = input.sprint();
   }

   public InputBuilder right(boolean flag) {
      this.right = flag;
      return this;
   }

   public InputBuilder left(boolean flag) {
      this.left = flag;
      return this;
   }

   public InputBuilder sprint(boolean flag) {
      this.sprint = flag;
      return this;
   }

   public Input build() {
      return new Input(this.forward, this.backward, this.left, this.right, this.jump, this.shift, this.sprint);
   }

   public InputBuilder() {
      this.forward = false;
      this.backward = false;
      this.left = false;
      this.right = false;
      this.jump = false;
      this.shift = false;
      this.sprint = false;
   }

   public InputBuilder forward(boolean flag) {
      this.forward = flag;
      return this;
   }
}
