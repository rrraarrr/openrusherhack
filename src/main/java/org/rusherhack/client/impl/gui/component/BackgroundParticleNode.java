package org.rusherhack.client.impl.gui.component;

import net.minecraft.world.phys.Vec2;

public final class BackgroundParticleNode {
   public double y;
   public double x;

   public void set(BackgroundParticleNode backgroundParticleNode) {
      this.x = backgroundParticleNode.x;
      this.y = backgroundParticleNode.y;
   }

   @Override
   public String toString() {
      double d = this.y;
      double d2 = this.x;
      return "Vec2d[" + d2 + ", " + d + "]";
   }

   public BackgroundParticleNode(BackgroundParticleNode backgroundParticleNode) {
      this.set(backgroundParticleNode);
   }

   public BackgroundParticleNode() {
   }

   public BackgroundParticleNode multiply(BackgroundParticleNode backgroundParticleNode) {
      return new BackgroundParticleNode(this.x * backgroundParticleNode.x, this.y * backgroundParticleNode.y);
   }

   public void setFromVec2(Vec2 vec2) {
      this.x = vec2.x;
      this.y = vec2.y;
   }

   public BackgroundParticleNode add(BackgroundParticleNode backgroundParticleNode) {
      return new BackgroundParticleNode(this.x + backgroundParticleNode.x, this.y + backgroundParticleNode.y);
   }

   public double distance(BackgroundParticleNode backgroundParticleNode) {
      double d = backgroundParticleNode.x - this.x;
      double d2 = backgroundParticleNode.y - this.y;
      return Math.sqrt(d * d + d2 * d2);
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      }

      if (obj instanceof BackgroundParticleNode backgroundParticleNode) {
         if (this.x == backgroundParticleNode.x && this.y == backgroundParticleNode.y) {
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public BackgroundParticleNode divide(double d) {
      return this.divide(new BackgroundParticleNode(d, d));
   }

   public double distanceSqr(BackgroundParticleNode backgroundParticleNode) {
      double d = backgroundParticleNode.x - this.x;
      double d2 = backgroundParticleNode.y - this.y;
      return d * d + d2 * d2;
   }

   public double distanceTo(double d, double d2) {
      d -= this.x;
      d2 -= this.y;
      return Math.sqrt(d * d + d2 * d2);
   }

   public static double distanceSqrBetween(double d, double d2, double d3, double d4) {
      d -= d3;
      d2 -= d4;
      return d * d + d2 * d2;
   }

   @Override
   public int hashCode() {
      long l = 7L;
      long l2 = 31L * l + Double.doubleToLongBits(this.x);
      long l3 = 31L * l2 + Double.doubleToLongBits(this.y);
      return (int)(l3 ^ l3 >> 32);
   }

   public BackgroundParticleNode add(double d, double d2) {
      return this.add(new BackgroundParticleNode(d, d2));
   }

   public static double distanceBetween(double d, double d2, double d3, double d4) {
      d -= d3;
      d2 -= d4;
      return Math.sqrt(d * d + d2 * d2);
   }

   public BackgroundParticleNode(double d, double d2) {
      this.x = d;
      this.y = d2;
   }

   public BackgroundParticleNode divide(BackgroundParticleNode backgroundParticleNode) {
      return new BackgroundParticleNode(this.x / backgroundParticleNode.x, this.y / backgroundParticleNode.y);
   }

   public BackgroundParticleNode scale(double d) {
      return this.multiply(new BackgroundParticleNode(d, d));
   }

   public double distanceSqrTo(double d, double d2) {
      d -= this.x;
      d2 -= this.y;
      return d * d + d2 * d2;
   }

   public void set(double d, double d2) {
      this.x = d;
      this.y = d2;
   }

   public BackgroundParticleNode(Vec2 vec2) {
      this.setFromVec2(vec2);
   }
}
