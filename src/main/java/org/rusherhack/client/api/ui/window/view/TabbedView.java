package org.rusherhack.client.api.ui.window.view;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.content.WindowContent;

public final class TabbedView extends SimpleView {
   private WindowView windowView = null;

   public void setActiveTabView(WindowView windowView2) {
      this.windowView = windowView2;
   }

   public double getTabViewHeight() {
      return this.getHeight() - this.getPersistentContentHeight();
   }

   public double getPersistentContentHeight() {
      double d = this.topPadding;

      for (Iterator it = this.getContent().iterator(); it.hasNext(); ) {
         WindowContent windowContent = (WindowContent)it.next();
         d += windowContent.getHeight() + this.contentPadding;
      }

      return d;
   }

   public TabbedView(String str, Window window, List<WindowContent> list) {
      super(str, window, list);
   }

   public List<WindowView> getTabs() {
      ArrayList list = new ArrayList();
      Iterator it = this.contentList.iterator();

      while (it.hasNext()) {
         WindowContent windowContent;
         if ((windowContent = (WindowContent)it.next()) instanceof WindowView) {
            list.add((WindowView)windowContent);
         }
      }

      return list;
   }

   public WindowView getActiveTabView() {
      return this.windowView;
   }

   @Override
   public double getLeftOffset() {
      return super.getLeftOffset();
   }

   public TabbedView(Window window, List<WindowContent> list) {
      super(window, list);
   }

   @Override
   public void renderViewContent(double d, double d2) {
      super.renderViewContent(d, d2);
   }

   @Override
   public List<WindowContent> getContent() {
      ArrayList list = new ArrayList();
      Iterator it = this.contentList.iterator();

      while (it.hasNext()) {
         WindowContent windowContent;
         if ((windowContent = (WindowContent)it.next()) instanceof WindowView) {
         } else {
            list.add(windowContent);
         }
      }

      return list;
   }

   @Override
   public double getTopOffset() {
      return this.getTabViewHeight();
   }
}
