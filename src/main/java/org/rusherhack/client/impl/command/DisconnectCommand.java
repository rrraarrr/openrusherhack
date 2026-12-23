package org.rusherhack.client.impl.command;
import net.minecraft.network.chat.Component;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.exceptions.ValidationException;

public final class DisconnectCommand extends Command {
   @CommandExecutor
   public String disconnect() {
      if (Globals.mc.level != null && Globals.mc.player != null) {
         Globals.mc.player.connection.getConnection().disconnect(Component.literal("[rusherhack] Disconnect upon request via command"));
         return null;
      } else {
         throw new ValidationException("You must be in-game to use this command.");
      }
   }

   public DisconnectCommand() {
      super("disconnect", "Disconnect from your current game session");
      String[] strings = new String[]{"dc", null, null};
      strings[1] = "quit";
      strings[2] = "leave";
      this.addAliases(strings);
   }
}
