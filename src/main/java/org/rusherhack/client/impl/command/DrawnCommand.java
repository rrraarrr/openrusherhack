package org.rusherhack.client.impl.command;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.api.feature.module.Module;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class DrawnCommand extends Command {
   public DrawnCommand() {
      super("drawn", "Toggle visibility of a module in the FeatureList");
   }

   @CommandExecutor
   @CommandExecutor$Argument("module")
   public String toggleDrawn(Module module) {
      boolean flag = !module.isDrawn();

      module.setDrawn(flag);
      String name = module.getName();
      if (!module.isDrawn()) {
         flag = true;
      } else {
         flag = false;
      }

      return "Set visibility of " + name + " to " + flag;
   }
}
