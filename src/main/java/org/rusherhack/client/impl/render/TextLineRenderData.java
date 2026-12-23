package org.rusherhack.client.impl.render;

import java.util.List;

public record TextLineRenderData(List<SizedGlyph> list, double amount, double amount2, double amount3, double amount4, double amount5) {
   public double getAmount2() {
      return this.amount2;
   }

   public double getAmount5() {
      return this.amount5;
   }

   public List<SizedGlyph> getList() {
      return this.list;
   }

   public double getAmount() {
      return this.amount;
   }

   public double getAmount4() {
      return this.amount4;
   }

   public double getAmount3() {
      return this.amount3;
   }
}
