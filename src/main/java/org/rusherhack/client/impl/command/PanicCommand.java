package org.rusherhack.client.impl.command;
import java.util.Iterator;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.interfaces.IToggleable;

public final class PanicCommand extends Command {
   @CommandExecutor
   private String panic() {
      Iterator it = RusherHackClient.rusherHackClient.getModuleManager().getIModuleList().iterator();

      while (it.hasNext()) {
         IModule module;
         if (!(module = (IModule)it.next()).getCategory().equals(ModuleCategory.CLIENT) && module instanceof IToggleable) {
            ((IToggleable)module).setToggled(false);
         }
      }

      return "Toggled off all modules";
   }

   public PanicCommand() {
      super("panic", "Turn off all modules");
      String[] strings = new String[]{"alloff", null};
      strings[1] = "disable";
      this.addAliases(strings);
   }
}
