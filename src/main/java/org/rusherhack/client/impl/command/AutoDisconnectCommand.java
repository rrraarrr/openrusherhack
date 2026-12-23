package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.module.combat.AutoDisconnect;

import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class AutoDisconnectCommand extends ModuleCommand {
   public final AutoDisconnect autoDisconnect;

   @CommandExecutor(subCommand = {"coordinates", "coords", "position"})
   @CommandExecutor$Argument({"x", "y", "z"})
   public String setCoordinates3D(double d, double d2, double d3) {
      return this.setCoordinates(d, d3);
   }

   @CommandExecutor(subCommand = {"coordinates", "coords", "position"})
   @CommandExecutor$Argument({"x", "z"})
   public String setCoordinates(double d, double d2) {
      double d3 = this.autoDisconnect.targetX = d;
      this.autoDisconnect.targetZ = d2;
      return "Coordinates set to " + d3 + ", " + d2;
   }

   public AutoDisconnectCommand(AutoDisconnect autoDisconnect2, IModule module) {
      super(module);
      this.autoDisconnect = autoDisconnect2;
   }
}
