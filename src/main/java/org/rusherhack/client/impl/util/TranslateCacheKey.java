package org.rusherhack.client.impl.util;

public record TranslateCacheKey(String text, String text2) {

   public String getText2() {
      return this.text2;
   }

   public String getText() {
      return this.text;
   }
}
