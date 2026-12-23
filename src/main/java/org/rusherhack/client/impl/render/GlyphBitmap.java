package org.rusherhack.client.impl.render;

import java.awt.image.BufferedImage;

public record GlyphBitmap(int count, int count2, double o, double amount, double amount2, BufferedImage image) {
   boolean isValid() {
      if (this.image != null && this.count > 0 && this.count2 > 0) {
         return true;
      } else {
         return false;
      }
   }

   public double getAmount2() {
      return this.amount2;
   }

   public BufferedImage getImage() {
      return this.image;
   }

   public int getCount2() {
      return this.count2;
   }

   public double getO() {
      return this.o;
   }

   public double getAmount() {
      return this.amount;
   }

   public int getCount() {
      return this.count;
   }
}
