package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.config.WaypointListConfig;
import org.rusherhack.client.impl.gui.window.WaypointsWindow;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.system.waypoint.IWaypointManager;
import org.rusherhack.client.api.system.waypoint.Waypoint;

public final class WaypointManager implements IWaypointManager {
   private final WaypointListConfig config = new WaypointListConfig();

   public void saveAndRefresh() {
      RusherHackClient.rusherHackClient.getConfigManager().saveConfig(this.config);
      WaypointsWindow.INSTANCE.refreshList();
   }

   @Override
   public void removeWaypoint(Waypoint waypoint) {
      this.config.getItems().remove(waypoint);
      WaypointsWindow.INSTANCE.refreshList();
   }

   @Override
   public List<Waypoint> getWaypoints() {
      return this.config.getItems();
   }

   @Override
   public List<Waypoint> getWaypointsForServer(String str) {
      ArrayList list = new ArrayList();
      Iterator it = this.config.getItems().iterator();

      while (it.hasNext()) {
         Waypoint waypoint;
         if ((waypoint = (Waypoint)it.next()).getServer().equalsIgnoreCase(str)) {
            list.add(waypoint);
         }
      }

      return list;
   }

   @Override
   public Waypoint getWaypointForCurrentServer(String str) {
      Iterator it = this.config.getItems().iterator();

      while (it.hasNext()) {
         Waypoint waypoint;
         if ((waypoint = (Waypoint)it.next()).getName().equalsIgnoreCase(str) && waypoint.getServer().equalsIgnoreCase(ServerState.serverState.getServerIP())) {
            return waypoint;
         }
      }

      return null;
   }

   public WaypointManager() {
      RusherHackClient.rusherHackClient.getConfigManager().registerConfig(this.config, this.config);
   }

   @Override
   public void addWaypoint(Waypoint waypoint) {
      this.config.addWaypoint(waypoint);
      WaypointsWindow.INSTANCE.refreshList();
   }
}
