package org.rusherhack.client.impl.command;
import baritone.api.BaritoneAPI;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.command.argument.StringCapture;
import org.rusherhack.core.command.exceptions.ValidationException;

public final class BaritoneCommand extends Command {
   @CommandExecutor
   @CommandExecutor$Argument("command")
   public void executeBaritone(StringCapture stringCapture) {
      if (Globals.mc.level != null && Globals.mc.player != null) {
         BaritoneAPI.getProvider().getPrimaryBaritone().getCommandManager().execute(stringCapture.string());
      } else {
         throw new ValidationException("You must be in-game to use this command.");
      }
   }

   public BaritoneCommand() {
      super("baritone", "Command wrapper for baritone");
      this.addAliases(new String[]{"b"});
   }
}
