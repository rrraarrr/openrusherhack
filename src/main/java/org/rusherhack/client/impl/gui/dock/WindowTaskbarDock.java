package org.rusherhack.client.impl.gui.dock;
import org.rusherhack.client.impl.util.WindowTaskbarItem;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.events.client.screen.EventScreen$Initialize;
import org.rusherhack.client.api.events.internal.EventRusherHack$PostInit;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class WindowTaskbarDock extends DockItemBar<WindowTaskbarItem> {
   private final List<WindowTaskbarItem> windowTaskbarItemList = new ArrayList<>();

   @Subscribe
   private void onScreenInitialize(EventScreen$Initialize initialize) {
      super.animation.restart();
      this.setExpanded(false);
      this.setExpanded(true);
   }

   public static int getItemPadding(WindowTaskbarDock windowTaskbarDock) {
      return windowTaskbarDock.padding;
   }

   @Subscribe
   private void onRusherHackPostInit(EventRusherHack$PostInit postInit) {
      Iterator it = RusherHackClient.rusherHackClient.getWindowManager().getFeatures().iterator();

      while (it.hasNext()) {
         Window window = (Window)it.next();
         this.windowTaskbarItemList.add(new WindowTaskbarItem(this, this, window));
      }
   }

   @Override
   public List<WindowTaskbarItem> getItems() {
      return this.windowTaskbarItemList;
   }

   public WindowTaskbarDock(int n) {
      super(n);
      RusherHackClient.eventBus.subscribe(this);
   }

   public static int getItemPadding2(WindowTaskbarDock windowTaskbarDock) {
      return windowTaskbarDock.padding;
   }

   public double getMaxItemWidth() {
      double d = this.getIconSize() + 4.0 + this.padding * 2;
      double d2 = 0.0;

      for (WindowTaskbarItem windowTaskbarItem : this.windowTaskbarItemList) {
         double d3;
         if ((d3 = this.getFontRenderer().getStringWidth(windowTaskbarItem.window.getDisplayName()) * 0.8) > d2) {
            d2 = d3;
         }
      }

      double d4;
      return d4 = d + d2;
   }

   @Override
   public Color getAccentColor() {
      return RusherHackClient.rusherHackClient.getThemeManager().getWindowsTheme().getPrimaryColor();
   }

   public static int getItemPadding3(WindowTaskbarDock windowTaskbarDock) {
      return windowTaskbarDock.padding;
   }

   public double getIconSize() {
      return 18.0;
   }
}
