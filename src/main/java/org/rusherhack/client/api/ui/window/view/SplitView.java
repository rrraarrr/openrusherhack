package org.rusherhack.client.api.ui.window.view;

import java.util.ArrayList;
import org.rusherhack.client.api.feature.window.Window;

public final class SplitView extends WindowView {
   private WindowView windowView;
   private WindowView windowView2;
   private final double dividerWidth;
   private WindowView windowView3;

   public SplitView(String str, Window window, WindowView windowView4, WindowView windowView5, double d, WindowView windowView6) {
      super(str, window, new ArrayList<>());
      this.windowView = windowView4;
      this.windowView2 = windowView5;
      this.dividerWidth = d;
      this.windowView3 = windowView6;
      this.add(this.windowView);
      if (this.windowView2 != null) {
         this.add(this.windowView2);
      }

      this.add(this.windowView3);
   }

   public SplitView(String str, Window window, WindowView windowView4, WindowView windowView5) {
      this(str, window, windowView4, null, 0.0, windowView5);
   }

   @Override
   public void renderViewContent(double d, double d2) {
      double d3 = (this.getViewWidth() - this.dividerWidth) / 2.0 - 2.0;
      double d4 = this.getY() + 1.0;
      double d5 = this.getViewHeight() - 2.0;
      this.windowView.setX(this.getX() + 1.0);
      this.windowView.setY(d4);
      this.windowView.setViewWidth(d3);
      this.windowView.setViewHeight(d5);
      this.getHandler().getViewHandler().handleRenderViewContent(this.windowView, d, d2);
      if (this.windowView2 != null) {
         this.windowView2.setX(this.getX() + 1.0 + d3 + 1.0);
         this.windowView2.setY(d4);
         this.windowView2.setViewWidth(this.dividerWidth);
         this.windowView2.setViewHeight(d5);
         this.getHandler().getViewHandler().handleRenderViewContent(this.windowView2, d, d2);
      }

      this.windowView3.setX(this.getX() + this.getViewWidth() - 1.0 - d3);
      this.windowView3.setY(d4);
      this.windowView3.setViewWidth(d3);
      this.windowView3.setViewHeight(d5);
      this.getHandler().getViewHandler().handleRenderViewContent(this.windowView3, d, d2);
   }

   public SplitView(Window window, WindowView windowView4, WindowView windowView5) {
      this("unnamed", window, windowView4, windowView5);
   }
}
