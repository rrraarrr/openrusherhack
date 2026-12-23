package org.rusherhack.client.api.feature.command;

import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.feature.IFeatureConfigurable;
import org.rusherhack.core.interfaces.IToggleable;

public class ToggleableFeatureCommand extends FeatureCommand {
   @CommandExecutor
   private String toggle() {
      IFeatureConfigurable featureConfigurable;
      if ((featureConfigurable = this.getFeature()) instanceof IToggleable) {
         IToggleable toggleable = (IToggleable)featureConfigurable;
         toggleable.toggle();
         return "Toggled " + featureConfigurable.getName() + " to " + toggleable.isToggled();
      } else {
         return "Feature " + featureConfigurable.getName() + " is not toggleable";
      }
   }

   public ToggleableFeatureCommand(IFeatureConfigurable featureConfigurable) {
      super(featureConfigurable);
   }
}
