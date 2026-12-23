package org.rusherhack.client.impl.command;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.command.exceptions.ValidationException;

public final class PitchCommand extends Command {
   @CommandExecutor
   @CommandExecutor$Argument("value")
   public String setPitch(double d) {
      long l = 16329946219061L;
      if (Globals.mc.level != null && Globals.mc.player != null) {
         Globals.mc.player.setXRot((float)d);
         long l2 = 720924085842740677L ^ l;
         return String.format("Set your pitch to %s", new Object[]{d});
      } else {
         throw new ValidationException("You must be in-game to use this command.");
      }
   }

   public PitchCommand() {
      super("pitch", "Change your pitch");
   }
}
