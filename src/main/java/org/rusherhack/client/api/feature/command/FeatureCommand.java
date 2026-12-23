package org.rusherhack.client.api.feature.command;

import java.util.Iterator;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.feature.IFeatureConfigurable;
import org.rusherhack.core.setting.Setting;

public class FeatureCommand extends Command {
   private final IFeatureConfigurable feature;

   @Override
   public boolean isHidden() {
      return true;
   }

   public FeatureCommand(IFeatureConfigurable featureConfigurable) {
      super(featureConfigurable.getName().toLowerCase(), "Configure the " + featureConfigurable.getName() + " feature");
      this.feature = featureConfigurable;
      Iterator it = this.feature.getSettings().iterator();

      while (it.hasNext()) {
         Setting setting;
         AbstractCommand cmd;
         if ((cmd = (setting = (Setting)it.next()).createCommand(this)) != null) {
            this.registerSubCommand(cmd);
         }

         Iterator it2 = setting.getAllSubSettings().iterator();

         while (it2.hasNext()) {
            AbstractCommand cmd2;
            if ((cmd2 = ((Setting)it2.next()).createCommand(this)) != null) {
               this.registerSubCommand(cmd2);
            }
         }
      }
   }

   public IFeatureConfigurable getFeature() {
      return this.feature;
   }
}
