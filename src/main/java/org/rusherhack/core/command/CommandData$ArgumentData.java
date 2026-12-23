package org.rusherhack.core.command;

public record CommandData$ArgumentData(int count, String text, Class<?> classVal, boolean flag) {
   public Class<?> type() {
      return this.classVal;
   }

   public int index() {
      return this.count;
   }

   public boolean optional() {
      return this.flag;
   }

   public String name() {
      return this.text;
   }
}
