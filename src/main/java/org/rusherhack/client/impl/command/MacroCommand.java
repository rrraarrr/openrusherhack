package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.manager.Macro;
import java.util.Optional;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.command.argument.StringCapture;

public final class MacroCommand extends Command {
   @CommandExecutor(subCommand = {"delete", "del"})
   @CommandExecutor$Argument("macro")
   private String deleteMacro(Macro macro) {
      RusherHackClient.rusherHackClient.getMacroManager().removeMacro(macro);
      return "Removed macro " + macro.getName();
   }

   @CommandExecutor
   @CommandExecutor$Argument("macro")
   private void runMacro(Macro macro) {
      macro.onKeybindEvent();
   }

   @CommandExecutor(subCommand = "create")
   @CommandExecutor$Argument({"name", "key"})
   private String createMacro(String str, Optional<IKey> opt) {
      Macro macro;
      if ((macro = RusherHackClient.rusherHackClient.getMacroManager().createMacro(str)) != null) {
         String str2 = "Created macro " + str;
         opt.ifPresent(a -> {
            IKey key = a;
            Macro macro2 = macro;
            RusherHackClient.rusherHackClient.getBindManager().setBind(macro2, key);
         });
         return str2 + opt.<String>map(a2 -> {
            return " and bound to " + a2.getLabel(true);
         }).orElse("");
      } else {
         return "Macro " + str + " already exists";
      }
   }

   public MacroCommand() {
      super("macro", "Manage macros");
      this.addAliases(new String[]{"macros"});
   }

   @CommandExecutor(subCommand = "bind")
   @CommandExecutor$Argument({"macro", "bind"})
   private String bindMacro(Macro macro, IKey key) {
      RusherHackClient.rusherHackClient.getBindManager().setBind(macro, key);
      String name = macro.getName();
      return "Bound macro " + name + " to " + key.getLabel(true);
   }

   @CommandExecutor(subCommand = {"remove", "rm"})
   @CommandExecutor$Argument({"macro", "command"})
   private String removeCommand(Macro macro, String str) {
      return macro.getCommands().remove(str)
         ? "Removed command " + str + " from macro " + macro.getName()
         : "Command " + str + " does not exist in macro " + macro.getName();
   }

   @CommandExecutor(subCommand = "list")
   @CommandExecutor$Argument("macro")
   private String listMacros(Optional<Macro> opt) {
      StringBuilder sb = new StringBuilder();
      if (opt.isPresent()) {
         Macro macro = (Macro)opt.get();
         sb.append(macro.getName()).append(" commands:\n");
         int n = 0;

         for (int i = n; i < macro.getCommands().size(); i = ++n) {
            String str = macro.getCommands().get(n);
            sb.append(n + 1).append(". ").append(str);
            int size = macro.getCommands().size();
            if (n != size - 1) {
               sb.append("\n");
            }
         }
      } else {
         sb.append("Macros:\n");
         int n2 = 0;

         for (int j = n2; j < RusherHackClient.rusherHackClient.getMacroManager().getMacros().size(); j = ++n2) {
            Macro macro2 = RusherHackClient.rusherHackClient.getMacroManager().getMacros().get(n2);
            sb.append(n2 + 1).append(". ").append(macro2.getName()).append(" (").append(macro2.getCommands().size()).append(" commands)");
            int size2 = RusherHackClient.rusherHackClient.getMacroManager().getMacros().size();
            if (n2 != size2 - 1) {
               sb.append("\n");
            }
         }
      }

      return sb.toString();
   }

   @CommandExecutor(subCommand = "add")
   @CommandExecutor$Argument({"macro", "command"})
   private String addCommand(Macro macro, StringCapture stringCapture) {
      macro.getCommands().add(stringCapture.string());
      return "Added command \"" + stringCapture.string() + "\" to macro " + macro.getName();
   }
}
