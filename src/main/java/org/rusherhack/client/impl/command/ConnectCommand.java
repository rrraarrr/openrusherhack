package org.rusherhack.client.impl.command;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerData.Type;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class ConnectCommand extends Command {
   @CommandExecutor
   @CommandExecutor$Argument("server")
   public String connect(String str) {
      if (Globals.mc.level != null) {
         Globals.mc.level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE);
      }

      RusherHackAPI.schedule(
         () -> ConnectScreen.startConnecting(
            Globals.mc.screen, Globals.mc, ServerAddress.parseString(str), new ServerData("server", str, Type.OTHER), false, null
         )
      );
      return String.format("Attempting to connect to %s", new Object[]{str});
   }

   public ConnectCommand() {
      super("connect", "Connect to servers");
      String[] strings = new String[]{"join", null};
      strings[1] = "server";
      this.addAliases(strings);
   }
}
