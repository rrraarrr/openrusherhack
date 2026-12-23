package org.rusherhack.client.api.system.waypoint;

import java.util.List;

public interface IWaypointManager {
   void addWaypoint(Waypoint waypoint);

   List<Waypoint> getWaypoints();

   Waypoint getWaypointForCurrentServer(String str);

   void removeWaypoint(Waypoint waypoint);

   List<Waypoint> getWaypointsForServer(String str);
}
