package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.manager.ModuleManager;
import java.util.Iterator;
import java.util.StringJoiner;
import net.minecraft.ChatFormatting;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.command.annotations.CommandExecutor;

public final class ModulesCommand extends Command {
   @CommandExecutor
   private String listModules() {
      ModuleManager moduleManager = RusherHackClient.rusherHackClient.getModuleManager();
      StringJoiner joiner = new StringJoiner(", ");
      int n = 0;
      Iterator it = moduleManager.getIModuleList().iterator();

      while (it.hasNext()) {
         IModule module;
         if ((module = (IModule)it.next()).getCategory() == ModuleCategory.CLIENT) {
         } else {
            boolean flag = !(module instanceof ToggleableModule && !((ToggleableModule)module).isToggled());

            String str = "%s%s" + ChatFormatting.RESET;
            Object[] args = new Object[]{
               flag ? (module.isDrawn() ? ChatFormatting.GREEN : ChatFormatting.DARK_GREEN) : (module.isDrawn() ? ChatFormatting.RED : ChatFormatting.DARK_RED),
               null
            };
            String name = module.getName();
            n++;
            args[1] = name;
            joiner.add(String.format(str, args));
         }
      }

      Object[] args2 = new Object[]{n, null};
      args2[1] = joiner;
      return String.format("Modules {%s}: %s", args2);
   }

   public ModulesCommand() {
      super("modules", "Gets a list of modules");
      String[] strings = new String[]{"modulelist", null};
      strings[1] = "module";
      this.addAliases(strings);
   }
}
