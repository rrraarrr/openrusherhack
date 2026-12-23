package org.rusherhack.client.impl.command;
import net.minecraft.util.Util;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.api.feature.command.arg.PlayerReference;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class NamemcCommand extends Command {
   public NamemcCommand() {
      super("namemc", "Opens up a namemc window with the provided name");
      String[] strings = new String[]{"name", null, null, null};
      strings[1] = "nmc";
      strings[2] = "names";
      strings[3] = "oldnames";
      this.addAliases(strings);
   }

   @CommandExecutor
   @CommandExecutor$Argument("player")
   public String openNameMC(PlayerReference playerReference) {
      Util.getPlatform().openUri("https://namemc.com/profile/" + playerReference.name());
      return "Opened browser";
   }
}
