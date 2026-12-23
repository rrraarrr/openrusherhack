package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.manager.ServerState;
import org.rusherhack.client.impl.module.world.Waypoints;

import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;
import net.minecraft.ChatFormatting;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.client.api.system.waypoint.Waypoint;
import org.rusherhack.client.api.utils.objects.Dimension;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.command.exceptions.CommandException;

public final class WaypointsCommand extends ModuleCommand {
   @Override
   public boolean isHidden() {
      return false;
   }

   @CommandExecutor(subCommand = {"remove", "delete", "del", "rm"})
   @CommandExecutor$Argument("name")
   private String removeWaypoint(String str) {
      String str2 = ServerState.serverState.getServerIP();
      boolean flag;
      if (flag = RusherHackClient.rusherHackClient.getWaypointManager().getWaypoints().removeIf(a -> {
         Waypoint waypoint = a;
         if ((Globals.mc.level == null || waypoint.getServer().equalsIgnoreCase(str2)) && waypoint.getName().equalsIgnoreCase(str)) {
            return true;
         } else {
            return false;
         }
      })) {
         RusherHackClient.rusherHackClient.getWaypointManager().saveAndRefresh();
      }

      if (flag) {
         return String.format("Removed all waypoints with the name \"%s\"", new Object[]{str});
      } else {
         return String.format("Could not find any waypoints with the name \"%s\"", new Object[]{str});
      }
   }

   @CommandExecutor(subCommand = "add")
   @CommandExecutor$Argument({"name", "x", "z", "dimension", "server"})
   public String addWaypointXZ(String str, double d, double d2, Optional<Dimension> opt, Optional<String> opt2) {
      if (Globals.mc.player == null) {
         throw new CommandException("Please specify the Y coordinate");
      } else {
         return this.addWaypointXYZ(str, d, Globals.mc.player.getY(), d2, opt, opt2);
      }
   }

   @CommandExecutor(subCommand = "toggle")
   @CommandExecutor$Argument("name")
   private String toggleWaypoint(String str) {
      long l = 63376513648669L;
      String str2 = ServerState.serverState.getServerIP();
      List list = Globals.mc.level == null ? RusherHackClient.rusherHackClient.getWaypointManager().getWaypoints() : RusherHackClient.rusherHackClient.getWaypointManager().getWaypointsForServer(str2);
      Iterator it = list.iterator();

      while (it.hasNext()) {
         Waypoint waypoint;
         if ((waypoint = (Waypoint)it.next()).getName().equalsIgnoreCase(str)) {
            boolean flag = !waypoint.isEnabled();

            waypoint.setEnabled(flag);
            RusherHackClient.rusherHackClient.getWaypointManager().saveAndRefresh();
            long l2 = 485689728430333082L ^ l;
            Object[] args = new Object[]{waypoint.getName(), null};
            args[1] = waypoint.isEnabled() ? "on" : "off";
            return String.format("Toggled waypoint \"%s\" %s", args);
         }
      }

      return String.format("Could not find any waypoints with the name \"%s\"", new Object[]{str});
   }

   @CommandExecutor(subCommand = "clear")
   private String clearWaypoints() {
      long l = 76344616829141L;
      if (Globals.mc.level == null) {
         RusherHackClient.rusherHackClient.getWaypointManager().getWaypoints().clear();
         RusherHackClient.rusherHackClient.getWaypointManager().saveAndRefresh();
         return "Cleared all waypoints";
      } else {
         String str = ServerState.serverState.getServerIP();
         RusherHackClient.rusherHackClient.getWaypointManager().getWaypoints().removeIf(a -> {
            Waypoint waypoint = a;
            return waypoint.getServer().equalsIgnoreCase(str);
         });
         RusherHackClient.rusherHackClient.getWaypointManager().saveAndRefresh();
         long l2 = 6640148073418210776L ^ l;
         return String.format("Cleared waypoints for server \"%s\"", new Object[]{str});
      }
   }

   @CommandExecutor(subCommand = "add")
   @CommandExecutor$Argument({"name", "x", "y", "z", "dimension", "server"})
   public String addWaypointXYZ(String str, double d, double d2, double d3, Optional<Dimension> opt, Optional<String> opt2) {
      long l = 22862976073769L;
      if (opt2.isEmpty() && Globals.mc.level == null) {
         throw new CommandException("Please specify the server");
      }

      String str2 = opt2.orElseGet(ServerState.serverState::getServerIP);
      Dimension dimension;
      if ((dimension = opt.orElseGet(Dimension::getLoaded)) == null) {
         throw new CommandException("Please specify the dimension");
      }

      Vec3 vec = new Vec3(d, d2, d3);
      RusherHackClient.rusherHackClient.getWaypointManager().addWaypoint(new Waypoint(str, str2, vec, dimension));
      long l2 = 4330737933081920428L ^ l;
      Object[] args = new Object[]{str, null, null, null};
      args[1] = vec.x;
      args[2] = vec.y;
      args[3] = vec.z;
      return String.format("Added waypoint %s at %.1f, %.1f, %.1f", args);
   }

   @CommandExecutor(subCommand = "add")
   @CommandExecutor$Argument("name")
   public String addWaypointHere(String str) {
      if (Globals.mc.level == null) {
         return "Please specify the coordinates, dimension, and server";
      }

      String str2 = ServerState.serverState.getServerIP();
      Vec3 vec = Globals.mc.player.position();
      RusherHackClient.rusherHackClient.getWaypointManager().addWaypoint(new Waypoint(str, str2, vec, Dimension.getLoaded()));
      return "Added waypoint " + str + " at your current position";
   }

   @CommandExecutor(subCommand = "list")
   private String listWaypoints() {
      StringJoiner joiner;
      (joiner = new StringJoiner("\n" + ChatFormatting.GREEN)).add("");
      String str = ServerState.serverState.getServerIP();
      List list = Globals.mc.level == null ? RusherHackClient.rusherHackClient.getWaypointManager().getWaypoints() : RusherHackClient.rusherHackClient.getWaypointManager().getWaypointsForServer(str);

      for (Iterator it = list.iterator(); it.hasNext(); ) {
         Waypoint waypoint = (Waypoint)it.next();
         Object[] args = new Object[]{waypoint.getName(), null, null, null};
         Object[] args2 = new Object[]{waypoint.getPos().x, null, null};
         args2[1] = waypoint.getPos().y;
         args2[2] = waypoint.getPos().z;
         args[1] = String.format("(%.1f, %.1f, %.1f)", args2);
         args[2] = waypoint.getServer();
         args[3] = waypoint.getDimension().getDisplayName();
         joiner.add(String.format("Name: %s, Pos: %s, Server: %s, Dimension: %s", args));
      }

      return joiner.toString();
   }

   public WaypointsCommand(Waypoints waypoints, IModule module) {
      super(module);
   }
}
