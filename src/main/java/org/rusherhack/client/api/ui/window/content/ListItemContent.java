package org.rusherhack.client.api.ui.window.content;

import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.view.ListView;
import org.rusherhack.client.api.ui.window.view.ListView$Column;
import org.rusherhack.client.api.ui.window.view.WindowView;

public abstract class ListItemContent extends WindowContent {
   public final ListView<?> listView;
   private long lastClickTime = 0L;
   private static final long g = 500L;

   public void onDoubleClick() {
   }

   public boolean isSelected() {
      if (this.listView.getSelectedItem() == this) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public double getWidth() {
      return this.listView.getWidth();
   }

   @Override
   public double getHeight() {
      return this.getFontRenderer().getFontHeight() + 2.0;
   }

   public ListView<?> getListView() {
      return this.listView;
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      return false;
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.isHovered(d, d2)) {
         if (n == 0 && this.isSelected() && System.currentTimeMillis() - this.lastClickTime < g) {
            this.onDoubleClick();
         }

         this.listView.setSelectedItem(this);
         this.lastClickTime = System.currentTimeMillis();
         if (n == 0) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void renderContent(double d, double d2, WindowView windowView) {
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3) {
      return false;
   }

   public abstract String getAsString(ListView$Column column);

   public ListItemContent(Window window, ListView<?> listView2) {
      super(window);
      this.listView = listView2;
   }

   @Override
   public boolean charTyped(char ch) {
      return false;
   }
}
