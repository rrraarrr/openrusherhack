package org.rusherhack.client.impl.command;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;

public final class ShutdownCommand extends Command {
   @CommandExecutor
   public String shutdown() {
      Globals.mc.stop();
      return "Stopping";
   }

   public ShutdownCommand() {
      super("shutdown", "Stop the client");
      String[] strings = new String[]{"stop", null, null};
      strings[1] = "end";
      strings[2] = "exit";
      this.addAliases(strings);
   }
}
