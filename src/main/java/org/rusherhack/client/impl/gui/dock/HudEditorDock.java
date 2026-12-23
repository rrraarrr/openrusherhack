package org.rusherhack.client.impl.gui.dock;
import org.rusherhack.client.impl.gui.screen.RusherHackScreen;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;

public final class HudEditorDock extends DockItemBar<ScreenTabDockItem> {
   private final List<ScreenTabDockItem> screenTabDockItemList = new ArrayList<>();

   public HudEditorDock(int n) {
      super(n);
      Iterator it = RusherHackClient.rusherHackClient.getThemeManager().getRusherHackScreenList().iterator();

      while (it.hasNext()) {
         RusherHackScreen rusherHackScreen = (RusherHackScreen)it.next();
         this.screenTabDockItemList.add(new ScreenTabDockItem(this, rusherHackScreen));
      }
   }

   @Override
   public List<ScreenTabDockItem> getItems() {
      return this.screenTabDockItemList;
   }

   @Override
   public Color getAccentColor() {
      return RusherHackClient.rusherHackClient.getThemeManager().getClickGuiTheme().getPrimaryColor();
   }

   @Override
   public double getScale() {
      return RusherHackAPI.getThemeManager().getClickGuiHandler().getScale();
   }
}
