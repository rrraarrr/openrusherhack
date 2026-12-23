package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.manager.ClientCommandManager;
import java.util.Iterator;
import java.util.StringJoiner;
import net.minecraft.ChatFormatting;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.api.feature.hud.HudElement;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.CommandData;
import org.rusherhack.core.command.CommandUtils;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.feature.IFeature;

public final class HelpCommand extends Command {
   public HelpCommand() {
      super("help", "Shows a list of all commands");
   }

   @Override
   public boolean isHidden() {
      return true;
   }

   @CommandExecutor
   @CommandExecutor$Argument("feature")
   private String showFeatureHelp(IFeature feature) {
      String str = "";
      String str2;
      if (feature instanceof AbstractCommand) {
         String str3;
         str2 = str3 = "Command: ";
      } else if (feature instanceof IModule) {
         String str4;
         str2 = str4 = "Module: ";
      } else {
         if (feature instanceof HudElement) {
            str = "Hud Element: ";
         }

         str2 = str;
      }

      String str5 = str2 + feature.getName() + "\nDescription: " + feature.getDescription();
      if (feature instanceof AbstractCommand) {
         str5 = str5 + "\nUsage: ";
         CommandData data = RusherHackClient.rusherHackClient.getClientCommandManager().getCommandData((AbstractCommand)feature);

         for (Iterator it = CommandUtils.generateSyntaxList(data, true, true).iterator(); it.hasNext(); ) {
            String str6 = (String)it.next();
            str5 = str5 + "\n" + str6;
         }
      }

      return str5;
   }

   @CommandExecutor
   private String listCommands() {
      ClientCommandManager clientCommandManager = RusherHackClient.rusherHackClient.getClientCommandManager();
      StringJoiner joiner = new StringJoiner(", ");
      int n = 0;
      Iterator it = clientCommandManager.getFeatures().iterator();

      while (it.hasNext()) {
         AbstractCommand cmd;
         if ((cmd = (AbstractCommand)it.next()).isHidden()) {
         } else {
            String str = String.valueOf(ChatFormatting.GREEN);
            String name = cmd.getName();
            n++;
            joiner.add(str + name + ChatFormatting.RESET);
         }
      }

      Object[] args = new Object[]{n, null};
      args[1] = joiner;
      return String.format("Commands {%s}: %s", args);
   }
}
