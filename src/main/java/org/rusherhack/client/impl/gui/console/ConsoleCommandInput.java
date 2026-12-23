package org.rusherhack.client.impl.gui.console;

import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.content.component.TextFieldComponent;

public final class ConsoleCommandInput extends TextFieldComponent {
   public final ConsoleWindow consoleWindow;

   public ConsoleCommandInput(ConsoleWindow consoleWindow2, Window window, String str, double d) {
      super(window, str, d);
      this.consoleWindow = consoleWindow2;
   }

   private void applyHistoryEntry() {
      if (this.consoleWindow.historyIndex < this.consoleWindow.stringList.size()) {
         this.consoleWindow.consoleCommandInput.setValue(this.consoleWindow.stringList.get(this.consoleWindow.historyIndex));
      } else {
         this.consoleWindow.consoleCommandInput.setValue("");
      }
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      boolean flag = super.keyTyped(n, n2, n3);
      if (this.consoleWindow.stringList.isEmpty()) {
         return flag;
      }

      if (n == 265 && this.consoleWindow.historyIndex > 0) {
         this.consoleWindow.historyIndex--;
         this.applyHistoryEntry();
         return flag;
      }

      if (n == 264 && this.consoleWindow.historyIndex < this.consoleWindow.stringList.size()) {
         this.consoleWindow.historyIndex++;
         this.applyHistoryEntry();
      }

      return flag;
   }
}
