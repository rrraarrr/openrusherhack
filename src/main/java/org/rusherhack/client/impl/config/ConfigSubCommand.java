package org.rusherhack.client.impl.config;
import org.rusherhack.client.impl.module.client.ConfigModule;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Optional;
import java.util.StringJoiner;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.command.exceptions.CommandException;
import org.rusherhack.core.feature.IFeature;
import org.rusherhack.core.interfaces.IReferenceable;
import org.rusherhack.core.setting.Setting;

public final class ConfigSubCommand extends AbstractCommand {
   private final GlobalConfig globalConfig = RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig();

   @CommandExecutor(subCommand = "clear")
   private String clearGlobalConfigs() {
      this.globalConfig.getEntries().clear();
      RusherHackClient.rusherHackClient.getConfigManager().saveConfig(this.globalConfig);
      return "Cleared list of global configs";
   }

   @CommandExecutor(subCommand = {"remove", "rm", "del", "delete"})
   @CommandExecutor$Argument({"feature", "setting"})
   private String removeGlobalConfig(IFeature feature, Optional<Setting<?>> opt) {
      long l = 79965907670751L;
      if (opt.isPresent()) {
         if (this.globalConfig.unregisterEntry((IReferenceable)opt.get())) {
            RusherHackClient.rusherHackClient.getConfigManager().saveConfig(this.globalConfig);
            long l2 = 2656009105473710491L ^ l;
            return String.format("Removed %s from global config", new Object[]{((Setting)opt.get()).getReferenceKey()});
         } else {
            throw new CommandException(String.format("%s is not in the global config", new Object[]{((Setting)opt.get()).getReferenceKey()}));
         }
      } else if (this.globalConfig.unregisterEntry(feature)) {
         RusherHackClient.rusherHackClient.getConfigManager().saveConfig(this.globalConfig);
         long l3 = 6437546459053204979L ^ l;
         return String.format("Removed %s from global config", new Object[]{feature.getReferenceKey()});
      } else {
         throw new CommandException("Failed to remove from global config");
      }
   }

   public ConfigSubCommand(ConfigModule configModule, String str, String str2) {
      super(str, str2);
   }

   @CommandExecutor(subCommand = "list")
   private String listGlobalConfigs() {
      StringJoiner joiner = new StringJoiner("\n");
      HashMap map = this.globalConfig.getEntries();
      int n = 1;

      for (Iterator it = map.keySet().iterator(); it.hasNext(); ) {
         String str = (String)it.next();
         joiner.add(n++ + ". " + str);
      }

      return joiner.toString();
   }

   @CommandExecutor(subCommand = "add")
   @CommandExecutor$Argument({"feature", "setting"})
   private String addGlobalConfig(IFeature feature, Optional<Setting<?>> opt) {
      long l = 50938239295677L;
      if (opt.isPresent() && this.globalConfig.registerEntry((IReferenceable)opt.get())) {
         RusherHackClient.rusherHackClient.getConfigManager().saveConfig(this.globalConfig);
         long l2 = 8699031120397046344L ^ l;
         return String.format("Added %s to global config", new Object[]{((Setting)opt.get()).getReferenceKey()});
      } else if (this.globalConfig.registerEntry(feature)) {
         RusherHackClient.rusherHackClient.getConfigManager().saveConfig(this.globalConfig);
         long l3 = 9067034863316223581L ^ l;
         return String.format("Added %s to global config", new Object[]{feature.getReferenceKey()});
      } else {
         throw new CommandException("Failed to add to global config");
      }
   }
}
