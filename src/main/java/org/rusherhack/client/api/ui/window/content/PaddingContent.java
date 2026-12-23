package org.rusherhack.client.api.ui.window.content;

import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.view.WindowView;

public final class PaddingContent extends WindowContent {
   private final double width;
   private final double height;

   @Override
   public double getWidth() {
      return this.width;
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3) {
      return false;
   }

   @Override
   public boolean charTyped(char ch) {
      return false;
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      return false;
   }

   @Override
   public void renderContent(double d, double d2, WindowView windowView) {
   }

   @Override
   public double getHeight() {
      return this.height;
   }

   public PaddingContent(Window window, double d, double d2) {
      super(window);
      this.width = d;
      this.height = d2;
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      return false;
   }
}
