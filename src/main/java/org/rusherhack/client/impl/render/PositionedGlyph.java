package org.rusherhack.client.impl.render;

public record PositionedGlyph(GlyphRenderData Z, double amount, double amount2, int count) {
   public double getAmount() {
      return this.amount;
   }

   public GlyphRenderData getGlyphRenderData() {
      return this.Z;
   }

   public double getAmount2() {
      return this.amount2;
   }

   public int getCount() {
      return this.count;
   }
}
