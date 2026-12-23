package org.rusherhack.client.api.ui.window.context;

public record ContextAction(String text, Runnable runnable) {
   public String name() {
      return this.text;
   }

   public Runnable action() {
      return this.runnable;
   }
}
