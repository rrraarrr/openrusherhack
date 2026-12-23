package org.rusherhack.client.impl.command;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.command.argument.StringCapture;
import org.rusherhack.core.command.exceptions.ValidationException;
import org.rusherhack.core.setting.Setting;

public final class SendCommand extends Command {
   public SendCommand() {
      super("send", "Send a chat message to the server");

      this.addAliases(new String[]{"chat"});
   }

   @CommandExecutor
   @CommandExecutor$Argument("string")
   private void send(StringCapture stringCapture) {
      if (Globals.mc.level != null && Globals.mc.player != null) {
         String str;
         if ((str = stringCapture.string()).startsWith("/")) {
            Globals.mc.player.connection.sendCommand(str.substring(1));
         } else {
            Globals.mc.player.connection.sendChat(str);
         }
      } else {
         throw new ValidationException("You must be in-game to use this command.");
      }
   }
}
