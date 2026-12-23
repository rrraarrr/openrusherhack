package org.rusherhack.client.api.system;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.window.PinnableWindow;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.window.WindowHandlerBase;
import org.rusherhack.core.feature.IFeatureManager;

public interface IWindowManager extends IFeatureManager<Window> {
   IFontRenderer getFontRenderer();

   WindowHandlerBase getWindowHandler();

   IRenderer2D getRenderer();

   void popupWindow(Window window);

   void closePopup(Window window);

   void moveToTop(Window window);

   @Nullable
   default Window getFocusedWindow() {
      List list;
      if ((list = this.getVisibleWindows()).isEmpty()) {
         return null;
      }

      int size = list.size();
      Window window;
      return (window = (Window)list.get(size - 1)).isFocused() ? window : null;
   }

   default List<Window> getVisibleWindows() {
      boolean flag = Globals.mc.screen != RusherHackAPI.getThemeManager().getWindowsScreen();

      ArrayList list = new ArrayList();
      Iterator it = this.getFeatures().iterator();

      label33:
      while (true) {
         Iterator it2 = it;

         Window window;
         while (true) {
            if (!it2.hasNext()) {
               return list;
            }

            window = (Window)it.next();
            if (!flag) {
               break;
            }

            if (!(window instanceof PinnableWindow)) {
               continue label33;
            }

            if (((PinnableWindow)window).isPinned()) {
               break;
            }

            it2 = it;
         }

         if (!window.isHidden()) {
            list.add(window);
         }
      }
   }
}
