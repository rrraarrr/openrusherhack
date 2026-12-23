package org.rusherhack.client;

public record StyledChar(String text, int count) {
   public String getText() {
      return this.text;
   }

   public int getCount() {
      return this.count;
   }
}
