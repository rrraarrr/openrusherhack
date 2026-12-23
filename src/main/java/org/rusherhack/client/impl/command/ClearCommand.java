package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.gui.console.ConsoleWindow;
import org.rusherhack.client.impl.gui.screen.WindowsScreen;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.setting.Setting;

public final class ClearCommand extends Command {
   @CommandExecutor
   private String clearChat() {
      long l = 1557786911488L;
      if (Globals.mc.screen instanceof WindowsScreen) {
         ConsoleWindow.INSTANCE.getConsoleLogView().clear();
         long l2 = 1479434440397650639L ^ l;
         return "Cleared console";
      } else {
         Globals.mc.gui.getChat().clearMessages(false);
         long l3 = 2358242169222555912L ^ l;
         return "Cleared chat";
      }
   }

   public ClearCommand() {
      super("clear", "Clear chat and console output");

      String[] strings = new String[]{"clr", null, null};
      strings[1] = "cl";
      strings[2] = "clean";
      this.addAliases(strings);
   }
}
