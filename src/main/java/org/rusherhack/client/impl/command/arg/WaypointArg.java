package org.rusherhack.client.impl.command.arg;
import org.rusherhack.client.impl.manager.ServerState;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.system.waypoint.Waypoint;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class WaypointArg implements IArg<Waypoint> {
   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      Iterator it = RusherHackClient.rusherHackClient.getWaypointManager().getWaypointsForServer(ServerState.serverState.getServerIP()).iterator();

      while (it.hasNext()) {
         Waypoint waypoint;
         if ((waypoint = (Waypoint)it.next()).getName().toLowerCase().contains(str.toLowerCase())) {
            list.add(waypoint.getName());
         }
      }

      return list;
   }

   public Waypoint parse(CommandProcessingSink sink, String str) {
      Optional opt;
      if ((opt = RusherHackClient.rusherHackClient.getWaypointManager().getWaypointsForServer(ServerState.serverState.getServerIP()).stream().filter(a -> {
         Waypoint waypoint = a;
         return waypoint.getName().equalsIgnoreCase(str);
      }).findFirst()).isPresent()) {
         return (Waypoint)opt.get();
      }

      throw new ArgumentException(String.format("Waypoint \"%s\" not found", new Object[]{str}));
   }
}
