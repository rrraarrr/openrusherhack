package org.rusherhack.client.impl.render;

public record GlyphRenderData(int count, int count2, int count3, int count4, double amount, double amount2, double amount3, double amount4, double amount5) {
   static final GlyphRenderData glyphRenderData = new GlyphRenderData(0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, 0.0);

   boolean hasSize() {
      if (this.count3 > 0 && this.count4 > 0) {
         return true;
      } else {
         return false;
      }
   }

   public int getCount4() {
      return this.count4;
   }

   public double getAmount2() {
      return this.amount2;
   }

   public double getAmount4() {
      return this.amount4;
   }

   public double getAmount() {
      return this.amount;
   }

   public int getCount() {
      return this.count;
   }

   public int getCount2() {
      return this.count2;
   }

   public double getAmount5() {
      return this.amount5;
   }

   public double getAmount3() {
      return this.amount3;
   }

   public int getCount3() {
      return this.count3;
   }
}
