package org.rusherhack.client.impl.command;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.api.feature.module.Module;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class NotifyCommand extends Command {
   public NotifyCommand() {
      super("notify", "Toggles module toggle notifications");
   }

   @CommandExecutor
   @CommandExecutor$Argument("module")
   public String toggleNotify(Module module) {
      long l = 57807770523524L;
      boolean flag = !module.shouldNotify();

      module.setNotify(flag);
      long l2 = 1865029734783640030L ^ l;
      Object[] args = new Object[]{module.shouldNotify() ? "Enabled" : "Disabled", null};
      args[1] = module.getName();
      return String.format("%s %s's notifications", args);
   }
}
