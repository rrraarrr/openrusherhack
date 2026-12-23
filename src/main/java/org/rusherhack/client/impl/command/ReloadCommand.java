package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.gui.screen.RusherHackScreen;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;

public final class ReloadCommand extends Command {
   public ReloadCommand() {
      super("reload", "Reloads RusherHack");
   }

   @CommandExecutor
   private void reload() {
      if (Globals.mc.screen instanceof RusherHackScreen) {
         Globals.mc.screen.onClose();
      }

      RusherHackAPI.schedule(RusherHackClient::initialize);
   }
}
