package org.rusherhack.client.api.ui.window;

import org.rusherhack.client.api.ui.window.content.WindowContent;
import org.rusherhack.client.api.ui.window.view.WindowView;

public abstract class WindowViewHandlerBase {
   public final WindowHandlerBase windowHandler;

   public boolean handleViewMouseClicked(WindowView windowView, double d, double d2, int n) {
      boolean flag = false;

      for (WindowContent windowContent : windowView.getContent()) {
         if (this.windowHandler.getContentHandler().handleMouseClicked(windowContent, d, d2, n, windowView)) {
            flag = true;
         }
      }

      return flag;
   }

   public void handleRenderViewContent(WindowView windowView, double d, double d2) {
      windowView.renderViewContent(d, d2);
   }

   public WindowViewHandlerBase(WindowHandlerBase windowHandlerBase) {
      this.windowHandler = windowHandlerBase;
   }
}
