package org.rusherhack.client.impl.render;

import java.util.List;

public record PositionedTextLine(List<PositionedGlyph> list, double amount) {
   public List<PositionedGlyph> getList() {
      return this.list;
   }

   public double getAmount() {
      return this.amount;
   }
}
