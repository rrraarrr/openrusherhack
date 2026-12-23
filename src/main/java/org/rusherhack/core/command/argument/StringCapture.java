package org.rusherhack.core.command.argument;

public record StringCapture(String w) {
   public String string() {
      return this.w;
   }
}
