package org.rusherhack.client.api.ui.window;

import com.google.common.collect.ImmutableList;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.ui.ElementHandlerBase;
import org.rusherhack.client.api.ui.window.view.WindowView;

public abstract class WindowHandlerBase extends ElementHandlerBase<Window> {
   @Override
   public void initialize() {
   }

   public void renderElement(Window window, RenderContext context, double d, double d2) {
      IRenderer2D renderer = this.getRenderer();
      context.pose();
      boolean flag;
      if (!(flag = renderer.isBuilding())) {
         renderer.begin(context.graphics(), this.getFontRenderer());
      }

      WindowView windowView = window.getRootView();
      this.renderWindowFrame(window, d, d2);
      int n = this.getFramePadding(WindowHandlerBase$WindowSide.LEFT);
      int n2 = this.getFramePadding(WindowHandlerBase$WindowSide.TOP);
      double d3 = window.getX() + n;
      double d4 = window.getY() + n2;
      double d5 = window.getWidth() - n - this.getFramePadding(WindowHandlerBase$WindowSide.RIGHT);
      double d6 = window.getHeight() - n2 - this.getFramePadding(WindowHandlerBase$WindowSide.BOTTOM);
      windowView.setX(d3);
      windowView.setY(d4);
      windowView.setViewWidth(d5);
      windowView.setViewHeight(d6);
      renderer.scissorBox(d3, d4, d5, d6);
      this.getContentHandler().handleRenderContent(windowView, d, d2, null);
      renderer.popScissorBox();
      if (!flag) {
         renderer.end();
      }
   }

   public boolean isElementHovered(Window window, double d, double d2) {
      double x = window.getX();
      double y = window.getY();
      double width = window.getWidth();
      double height = window.getHeight();
      if (d >= x && d <= x + width && d2 >= y && d2 <= y + height) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean charTyped(char ch) {
      Window window;
      return (window = RusherHackAPI.getWindowManager().getFocusedWindow()) != null ? window.charTyped(ch) : false;
   }

   public boolean consumeElementMouseRelease(Window window, double d, double d2, int n) {
      window.mouseReleased(d, d2, n);
      window.setDragging(false, 0.0, 0.0);
      return false;
   }

   @Override
   public void tick() {
      Iterator it = RusherHackAPI.getWindowManager().getVisibleWindows().iterator();

      while (it.hasNext()) {
         Window window = (Window)it.next();
         if (!this.isEnabled(window)) {
         } else {
            window.tick();
         }
      }
   }

   @Override
   public void consumeMouseRelease(double d, double d2, int n) {
      Iterator it = RusherHackAPI.getWindowManager().getVisibleWindows().iterator();

      while (it.hasNext()) {
         Window window = (Window)it.next();
         if (this.consumeElementMouseRelease(window, d, d2, n)) {
            return;
         }
      }
   }

   public WindowHandlerBase() {
      super(false);
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      Window window;
      return (window = RusherHackAPI.getWindowManager().getFocusedWindow()) != null ? window.keyTyped(n, n2, n3) : false;
   }

   @Override
   public List<Window> getElements() {
      return ImmutableList.copyOf(RusherHackAPI.getWindowManager().getFeatures());
   }

   public abstract void renderWindowFrame(Window window, double d, double d2);

   public abstract WindowContentHandlerBase getContentHandler();

   public abstract WindowViewHandlerBase getViewHandler();

   @Override
   public void consumeMouseMove(double d, double d2) {
      Window window;
      if ((window = RusherHackAPI.getWindowManager().getFocusedWindow()) != null) {
         window.mouseMoved(d, d2);
      }
   }

   public boolean consumeElementMouseClick(Window window, double d, double d2, int n) {
      if (window.isHovered(d, d2)) {
         this.moveElementToTop(window);
         window.setFocused(true);
         window.mouseClicked(d, d2, n);
         return true;
      } else {
         return false;
      }
   }

   public Color getWindowColor(Window window) {
      Color color = RusherHackAPI.colors().primaryColor().getValue();
      return window.isFocused() ? color : color.darker();
   }

   public void moveElementToTop(Window window) {
      RusherHackAPI.getWindowManager().moveToTop(window);
   }

   @Override
   public void renderElements(RenderContext context, double d, double d2) {
      Iterator it = RusherHackAPI.getWindowManager().getVisibleWindows().iterator();

      while (it.hasNext()) {
         Window window;
         if ((window = (Window)it.next()).isHidden()) {
         } else {
            this.renderElement(window, context, d, d2);
         }
      }
   }

   @Override
   public void setDefaultPositions() {
   }

   @Override
   public boolean consumeMouseClick(double d, double d2, int n) {
      List list = RusherHackAPI.getWindowManager().getVisibleWindows();
      ListIterator it = list.listIterator(list.size());
      boolean flag = false;

      label26:
      while (true) {
         for (ListIterator it2 = it; it2.hasPrevious(); it2 = it) {
            Window window;
            if (!(window = (Window)it.previous()).isHidden()) {
               if (!flag && this.consumeElementMouseClick(window, d, d2, n)) {
                  flag = true;
               } else {
                  window.setFocused(false);
               }
               continue label26;
            }
         }

         return false;
      }
   }

   public abstract int getFramePadding(WindowHandlerBase$WindowSide windowSide);
}
