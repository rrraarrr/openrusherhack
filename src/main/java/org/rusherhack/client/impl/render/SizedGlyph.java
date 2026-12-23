package org.rusherhack.client.impl.render;

public record SizedGlyph(GlyphRenderData glyphRenderData, double amount) {
   public double getAmount() {
      return this.amount;
   }

   public GlyphRenderData getGlyphRenderData() {
      return this.glyphRenderData;
   }
}
