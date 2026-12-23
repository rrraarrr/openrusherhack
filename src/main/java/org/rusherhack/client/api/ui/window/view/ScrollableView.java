package org.rusherhack.client.api.ui.window.view;

import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.api.feature.window.ResizeableWindow;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.content.WindowContent;
import org.rusherhack.client.api.utils.objects.Scrollbar;
import org.rusherhack.core.animation.Animation;
import org.rusherhack.core.animation.Easing;

public class ScrollableView extends SimpleView {
   public boolean isDraggingScrollbarGrip = false;
   public double prevMax;
   public final Scrollbar scrollbar;
   public double dragDeltaY = 0.0;

   public boolean shouldAutoJumpToBottom() {
      return false;
   }

   public Scrollbar getScrollbar() {
      return this.scrollbar;
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {
      this.isDraggingScrollbarGrip = false;
      super.mouseReleased(d, d2, n);
   }

   @Override
   public double getTopOffset() {
      return -this.scrollbar.getScrollOffset();
   }

   public void scrollToBottom() {
      double d = this.getContentHeight() - this.getHeight();
      this.scrollbar.clamp(true, d, d);
   }

   public void scrollToTop() {
      this.scrollbar.clamp(true, 0.0, 0.0);
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3) {
      boolean flag;
      if (!(flag = super.mouseScrolled(d, d2, d3)) && this.isHovered(d, d2) && this.canScroll()) {
         this.scrollbar.scroll(-d3 * 20.0, false);
         this.scrollbar.clamp(true, 0.0, this.getContentHeight() - this.getHeight());
      }

      return flag;
   }

   public void setDraggingGrip(boolean flag, double d) {
      this.isDraggingScrollbarGrip = flag;
      this.dragDeltaY = d;
   }

   public boolean canScroll() {
      if (this.getContentHeight() > this.getHeight()) {
         return true;
      } else {
         return false;
      }
   }

   public boolean isDraggingScrollbarGrip() {
      return this.isDraggingScrollbarGrip;
   }

   @Override
   public void renderViewContent(double d, double d2) {
      double d3 = this.getContentHeight() - this.getHeight();
      boolean flag = this.scrollbar.getScrollOffset() >= this.prevMax - this.getHeight() / 2.0;

      super.renderViewContent(d, d2);
      Window window;
      if (this.shouldAutoJumpToBottom()
         && (
            this.prevMax != d3 && flag
               || !this.canScroll()
               || (window = this.getWindow()) instanceof ResizeableWindow && ((ResizeableWindow)window).isResizing()
         )) {
         this.scrollbar.clamp(true, d3, d3);
      }

      if (this.canScroll()) {
         this.scrollbar.clamp(true, 0.0, d3);
      }

      this.prevMax = d3;
   }

   @Override
   public double getContentHeight() {
      double d = this.topPadding;

      for (Iterator it = this.contentList.iterator(); it.hasNext(); ) {
         WindowContent windowContent = (WindowContent)it.next();
         d += windowContent.getHeight() + this.contentPadding;
      }

      return d;
   }

   public ScrollableView(Window window, List<? extends WindowContent> list) {
      super(window, list);
      this.prevMax = 0.0;
      this.scrollbar = new Scrollbar(new Animation(Easing.LINEAR, 100L));
   }

   public ScrollableView(String str, Window window, List<? extends WindowContent> list) {
      super(str, window, list);
      this.prevMax = 0.0;
      this.scrollbar = new Scrollbar(new Animation(Easing.LINEAR, 100L));
   }
}
