package org.rusherhack.client.impl.command;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.pathing.goals.GoalBlock;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.api.system.waypoint.Waypoint;
import org.rusherhack.client.api.utils.objects.Dimension;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.command.exceptions.ValidationException;

public final class TravelCommand extends Command {
   public TravelCommand() {
      super("travel", "Tells baritone to go to one of your waypoints");
   }

   @CommandExecutor
   @CommandExecutor$Argument("waypoint")
   public String travel(Waypoint waypoint) {
      if (Globals.mc.level != null && Globals.mc.player != null) {
         IBaritone baritone = BaritoneAPI.getProvider().getPrimaryBaritone();
         Vec3 vec = waypoint.getPos();
         Dimension dimension = Dimension.getLoaded();
         if (waypoint.getDimension().equals(Dimension.OVERWORLD) && dimension.equals(Dimension.NETHER)) {
            vec = vec.multiply(0.125, 0.125, 0.125);
         } else if (waypoint.getDimension().equals(Dimension.NETHER) && dimension.equals(Dimension.OVERWORLD)) {
            vec = vec.multiply(8.0, 8.0, 8.0);
         }

         GoalBlock goalBlock = new GoalBlock((int)vec.x, (int)vec.y, (int)vec.z);
         baritone.getCustomGoalProcess().setGoalAndPath(goalBlock);
         String str = "Commanding baritone to travel to \"%s\".";
         return String.format(str, new Object[]{waypoint.getName()});
      } else {
         throw new ValidationException("You must be in-game to use this command.");
      }
   }
}
