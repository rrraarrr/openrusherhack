package org.rusherhack.client.impl.module.chat;
public enum TimestampsPunctuation {
   BRACKETS("[", "]"),
   PARENTHESES("(", ")"),
   CURLY_BRACKETS("{", "}"),
   ARROW("<", ">");

   private static final TimestampsPunctuation[] VALUES = $values();
   final String suffix;
   final String prefix;

   private static TimestampsPunctuation[] $values() {
      TimestampsPunctuation[] timestampsPunctuations = new TimestampsPunctuation[]{BRACKETS, null, null, null};
      timestampsPunctuations[1] = PARENTHESES;
      timestampsPunctuations[2] = CURLY_BRACKETS;
      timestampsPunctuations[3] = ARROW;
      return timestampsPunctuations;
   }

   TimestampsPunctuation(String str, String str2) {
      this.prefix = str;
      this.suffix = str2;
   }

   static {
   }

   public String getPrefix() {
      return this.prefix;
   }

   public String getSuffix() {
      return this.suffix;
   }
}
