package org.rusherhack.client.impl.render;

public record GlyphAtlasPos(int count, int count2) {
   public int getCount2() {
      return this.count2;
   }

   public int getCount() {
      return this.count;
   }
}
