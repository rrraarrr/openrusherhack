package org.rusherhack.client.impl.command;
import java.util.Iterator;
import java.util.Optional;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.feature.IFeature;
import org.rusherhack.core.feature.IFeatureConfigurable;
import org.rusherhack.core.setting.Setting;

public final class ResetCommand extends Command {
   private void resetHudElements() {
      for (Iterator it = RusherHackClient.rusherHackClient.getHudManager().getElements().iterator(); it.hasNext(); ) {
         ((IFeature)it.next()).reset();
      }
   }

   @CommandExecutor
   @CommandExecutor$Argument({"feature", "setting"})
   private String executeReset(IFeature feature, Optional<String> opt) {
      long l = 138355804527211L;
      if (opt.isPresent()) {
         if (feature instanceof IFeatureConfigurable) {
            Setting setting;
            if ((setting = ((IFeatureConfigurable)feature).getSetting((String)opt.get())) == null) {
               return String.format("Could not find setting \"%s\"", new Object[]{opt.get()});
            } else {
               setting.reset(true);
               long l2 = 8767739973940226131L ^ l;
               Object[] args = new Object[]{setting.getName(), null};
               args[1] = feature.getName();
               return String.format("Reset %s setting for %s", args);
            }
         } else {
            return String.format("%s is not configurable", new Object[]{feature.getName()});
         }
      } else if (feature.reset()) {
         return String.format("Reset %s", new Object[]{feature.getName()});
      } else {
         return String.format("Could not reset %s", new Object[]{feature.getName()});
      }
   }

   @CommandExecutor(subCommand = "all")
   private String resetAll() {
      this.resetModules();
      this.resetHudElements();
      this.resetWindows();
      return "Reset all settings";
   }

   @CommandExecutor(subCommand = "modules")
   private String resetModules() {
      for (Iterator it = RusherHackClient.rusherHackClient.getModuleManager().getIModuleList().iterator(); it.hasNext(); ) {
         ((IModule)it.next()).reset();
      }

      return "Reset all modules";
   }

   public ResetCommand() {
      super("reset", "Reset a feature's settings to their defaults");
      this.addAliases(new String[]{"default"});
   }

   private void resetWindows() {
      for (Iterator it = RusherHackClient.rusherHackClient.getWindowManager().getFeatures().iterator(); it.hasNext(); ) {
         ((IFeature)it.next()).reset();
      }
   }
}
