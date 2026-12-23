package org.rusherhack.client.impl.gui.list;
import org.rusherhack.client.impl.gui.window.WaypointPopup;
import org.rusherhack.client.impl.gui.window.WaypointsWindow;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.system.waypoint.Waypoint;
import org.rusherhack.client.api.ui.window.content.ListItemContent;
import org.rusherhack.client.api.ui.window.context.ContextAction;
import org.rusherhack.client.api.ui.window.view.ListView$Column;

public final class WaypointItemContent extends ListItemContent {
   public final Waypoint waypoint;
   public final WaypointsWindow waypointsWindow;

   @Override
   public String getAsString(ListView$Column column) {
      if (column == this.waypointsWindow.nameColumn) {
         return this.waypoint.getName();
      } else if (column == this.waypointsWindow.c) {
         return this.waypoint.getServer();
      } else if (column == this.waypointsWindow.toggledColumn) {
         return this.waypoint.isEnabled() ? "Enabled" : "Disabled";
      } else {
         return "null";
      }
   }

   @Nullable
   @Override
   public List<ContextAction> getContextMenu() {
      ArrayList list = new ArrayList();
      list.add(new ContextAction("Edit", () -> RusherHackAPI.getWindowManager().popupWindow(new WaypointPopup(this.waypointsWindow, this.waypoint))));
      list.add(new ContextAction("Toggle", () -> {
         Waypoint waypoint2 = this.waypoint;
         boolean flag = !this.waypoint.isEnabled();

         waypoint2.setEnabled(flag);
         RusherHackClient.rusherHackClient.getWaypointManager().saveAndRefresh();
      }));
      list.add(new ContextAction("Delete", () -> RusherHackClient.rusherHackClient.getWaypointManager().removeWaypoint(this.waypoint)));
      return list;
   }

   public WaypointItemContent(WaypointsWindow waypointsWindow2, Window window, Waypoint waypoint2) {
      super(window, waypointsWindow2.listView);
      this.waypointsWindow = waypointsWindow2;
      this.waypoint = waypoint2;
   }
}
