package org.rusherhack.client.impl.command;
import java.util.Optional;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.feature.IFeature;
import org.rusherhack.core.interfaces.IToggleable;

public final class ToggleCommand extends Command {
   public ToggleCommand() {
      super("toggle", "Toggle features on/off");
      this.addAliases(new String[]{"t"});
   }

   @CommandExecutor
   @CommandExecutor$Argument({"feature", "state"})
   private String toggle(IFeature feature, Optional<Boolean> opt) {
      if (feature instanceof IToggleable toggleable) {
         opt.ifPresentOrElse(toggleable::setToggled, toggleable::toggle);
         return "Toggled " + feature.getName() + " to " + (toggleable.isToggled() ? "on" : "off");
      } else {
         return "Feature is not toggleable";
      }
   }
}
