package org.rusherhack.client.impl.gui.window;
import org.rusherhack.client.impl.gui.list.WaypointItemContent;
import org.rusherhack.client.impl.module.world.Waypoints;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.internal.EventRusherHack$PostInit;
import org.rusherhack.client.api.feature.window.ResizeableWindow;
import org.rusherhack.client.api.render.graphic.VectorGraphic;
import org.rusherhack.client.api.system.waypoint.Waypoint;
import org.rusherhack.client.api.ui.window.content.ComboContent;
import org.rusherhack.client.api.ui.window.content.ComboContent$AnchorSide;
import org.rusherhack.client.api.ui.window.content.component.ButtonComponent;
import org.rusherhack.client.api.ui.window.context.ContextAction;
import org.rusherhack.client.api.ui.window.view.ListView;
import org.rusherhack.client.api.ui.window.view.ListView$Column;
import org.rusherhack.client.api.ui.window.view.TabbedView;
import org.rusherhack.client.api.ui.window.view.WindowView;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class WaypointsWindow extends ResizeableWindow {
   public final ListView$Column c;
   public final ListView<WaypointItemContent> listView;
   public static WaypointsWindow INSTANCE;
   public final ListView$Column nameColumn;
   public final ListView$Column toggledColumn;
   private final TabbedView tabbedView;
   private final ArrayList<WaypointItemContent> waypointItemContentList = new ArrayList<>();

   public WaypointsWindow() {
      super("Waypoints", 460.0, 310.0, 250.0, 100.0);
      INSTANCE = this;

      WaypointsWindow waypointsWindow;
      label13: {
         try {
            this.setIcon(new VectorGraphic("rusherhack/graphics/windows/waypoints_window.svg", 64, 64));
         } catch (Exception e) {
            RusherHackClient.logger.error("Failed to load waypoints window icon", new Object[]{e});
            waypointsWindow = this;
            break label13;
         }

         waypointsWindow = this;
      }

      waypointsWindow.setMinWidth(200.0);
      this.setMinHeight(100.0);
      this.listView = new ListView<>("Waypoints", this, this.waypointItemContentList);
      this.listView.getContextMenu().add(new ContextAction("New", () -> RusherHackAPI.getWindowManager().popupWindow(new WaypointPopup(this, null))));
      this.listView.setDeleteCallback(a -> RusherHackClient.rusherHackClient.getWaypointManager().removeWaypoint(a.waypoint));
      this.nameColumn = this.listView.addColumn("Name");
      this.c = this.listView.addColumn("Server");
      this.toggledColumn = this.listView.addColumn("Toggled", 0.75);
      ButtonComponent buttonComponent = new ButtonComponent(this, "Add", () -> RusherHackAPI.getWindowManager().popupWindow(new WaypointPopup(this, null)));
      ComboContent comboContent;
      (comboContent = new ComboContent(this)).addContent(buttonComponent, ComboContent$AnchorSide.RIGHT);
      this.tabbedView = new TabbedView(this, List.of(this.listView, comboContent));
      RusherHackClient.eventBus.subscribe(this);
   }

   @Subscribe
   private void onRusherHackPostInit(EventRusherHack$PostInit postInit) {
      this.refreshList();
   }

   public void refreshList() {
      this.waypointItemContentList.clear();
      Iterator it = RusherHackClient.rusherHackClient.getWaypointManager().getWaypoints().iterator();

      while (it.hasNext()) {
         Waypoint waypoint = (Waypoint)it.next();
         this.waypointItemContentList.add(new WaypointItemContent(this, this, waypoint));
      }

      this.listView.resort();
   }

   @Override
   public WindowView getRootView() {
      return this.tabbedView;
   }
}
