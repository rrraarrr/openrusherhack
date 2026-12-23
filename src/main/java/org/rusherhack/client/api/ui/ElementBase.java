package org.rusherhack.client.api.ui;

public abstract class ElementBase {
   private double y;
   private double x;

   public double getY() {
      return this.y;
   }

   public void setX(double d) {
      this.x = d;
   }

   public abstract double getWidth();

   public void setY(double d) {
      this.y = d;
   }

   public double getX() {
      return this.x;
   }

   public abstract double getHeight();
}
