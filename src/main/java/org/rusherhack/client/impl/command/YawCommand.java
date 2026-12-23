package org.rusherhack.client.impl.command;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.api.system.waypoint.Waypoint;
import org.rusherhack.client.api.utils.RotationUtils;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.command.exceptions.ValidationException;

public final class YawCommand extends Command {
   @CommandExecutor
   @CommandExecutor$Argument("value")
   public String setYaw(double d) {
      long l = 54023882604644L;
      if (Globals.mc.level != null && Globals.mc.player != null) {
         Globals.mc.player.setYRot((float)d);
         long l2 = 7433369810698724750L ^ l;
         return String.format("Set your yaw to %s", new Object[]{d});
      } else {
         throw new ValidationException("You must be in-game to use this command.");
      }
   }

   @CommandExecutor
   @CommandExecutor$Argument("waypoint")
   public String lookAtWaypoint(Waypoint waypoint) {
      return this.setYaw(RotationUtils.getRotations(waypoint.getPos())[0]);
   }

   public YawCommand() {
      super("yaw", "Change your yaw");
   }
}
