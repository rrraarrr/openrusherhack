package org.rusherhack.client.impl.command;
import java.util.Optional;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class PrefixCommand extends Command {
   public PrefixCommand() {
      super("prefix", "Change the chat command prefix");
   }

   @CommandExecutor
   @CommandExecutor$Argument("prefix")
   private String prefix(Optional<String> opt) {
      if (opt.isEmpty()) {
         return "Current command prefix is " + RusherHackClient.rusherHackClient.getClientCommandManager().getPrefix();
      }

      String str = (String)opt.get();
      RusherHackClient.rusherHackClient.getClientCommandManager().setPrefixAndSave(str);
      return "Set command prefix to " + str;
   }
}
