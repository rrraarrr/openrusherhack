package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.module.client.ConfigModule;

import java.io.File;
import java.util.Iterator;
import java.util.StringJoiner;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.command.FeatureCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.feature.IFeatureConfigurable;
import org.rusherhack.core.setting.Setting;

public final class ConfigFeatureCommand extends FeatureCommand {
   @CommandExecutor(subCommand = {"load", "set"})
   @CommandExecutor$Argument("profile name")
   private String loadProfile(String str) {
      long l = 7294760193173L;
      String str2 = str.replace(".json", "");
      Iterator it = RusherHackClient.rusherHackClient.getModuleManager().getConfigFiles().iterator();

      while (it.hasNext()) {
         String str3;
         if ((str3 = ((File)it.next()).getName().replace(".json", "")).equalsIgnoreCase(str2)) {
            ModuleManager moduleManager = RusherHackClient.rusherHackClient.getModuleManager();
            moduleManager.switchConfig(str3, true);
            long l2 = 4955097391571937553L ^ l;
            return String.format("Set active module profile to %s", new Object[]{str3});
         }
      }

      return String.format("Module profile %s not found", new Object[]{str2});
   }

   @CommandExecutor(subCommand = "list")
   private String listProfiles() {
      if (ConfigModule.file.exists() && ConfigModule.file.listFiles() != null) {
         StringJoiner joiner = new StringJoiner(", ");
         Iterator it = RusherHackClient.rusherHackClient.getModuleManager().getConfigFiles().iterator();

         while (it.hasNext()) {
            File file = (File)it.next();
            joiner.add(file.getName().replace(".json", ""));
         }

         return String.format("Module Profiles: %s", new Object[]{joiner.toString()});
      } else {
         return "Modules directory empty";
      }
   }

   @CommandExecutor(subCommand = "delete")
   @CommandExecutor$Argument("profile name")
   private String deleteProfile(String str) {
      String str2;
      if ((str2 = str.replace(".json", "")).equalsIgnoreCase(RusherHackClient.rusherHackClient.getModuleManager().getConfigName())) {
         return "This module profile is currently loaded!";
      }

      Iterator it = RusherHackClient.rusherHackClient.getModuleManager().getConfigFiles().iterator();

      while (it.hasNext()) {
         File file;
         String str3;
         if ((str3 = (file = (File)it.next()).getName().replace(".json", "")).equalsIgnoreCase(str2) && file.delete()) {
            return String.format("Deleted module profile %s", new Object[]{str3});
         }
      }

      return String.format("Module profile %s not found", new Object[]{str2});
   }

   @CommandExecutor(subCommand = "save")
   public String saveConfigs() {
      RusherHackClient.rusherHackClient.getConfigManager().save();
      return "Saved configs";
   }

   public ConfigFeatureCommand(ConfigModule configModule, IFeatureConfigurable featureConfigurable) {
      super(featureConfigurable);
   }

   @CommandExecutor
   public String showCurrentProfile() {
      return String.format("Current module profile: %s", new Object[]{RusherHackClient.rusherHackClient.getModuleManager().getConfigName()});
   }

   @CommandExecutor(subCommand = "reload")
   public String reloadConfigs() {
      RusherHackClient.rusherHackClient.getConfigManager().load();
      return "Reloaded configs";
   }

   @Override
   public boolean isHidden() {
      return false;
   }

   @CommandExecutor(subCommand = "create")
   @CommandExecutor$Argument("profile name")
   private String createProfile(String str) {
      long l = 59419817484265L;
      String str2 = str.replace(".json", "");
      Iterator it = RusherHackClient.rusherHackClient.getModuleManager().getConfigFiles().iterator();

      while (it.hasNext()) {
         String str3;
         if ((str3 = ((File)it.next()).getName().replace(".json", "")).equalsIgnoreCase(str2)) {
            return String.format("Module profile %s already exists", new Object[]{str3});
         }
      }

      ModuleManager moduleManager = RusherHackClient.rusherHackClient.getModuleManager();
      moduleManager.switchConfig(str2, true);
      long l2 = 5361861332061214871L ^ l;
      return String.format("Created and set active module profile to %s", new Object[]{str2});
   }
}
