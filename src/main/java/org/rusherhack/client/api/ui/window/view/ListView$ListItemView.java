package org.rusherhack.client.api.ui.window.view;

import java.util.List;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.content.ListItemContent;

public final class ListView$ListItemView<T extends org.rusherhack.client.api.ui.window.content.ListItemContent> extends ScrollableView {
   private final ListView<T> listView;
   public final ListView this$0;

   public ListView$ListItemView(ListView listView2, Window window, ListView listView3, List list) {
      super(window, list);
      this.this$0 = listView2;
      this.listView = listView3;
      super.contentPadding = super.topPadding = super.leftPadding = 0.0;
   }

   @Override
   public double getWidth() {
      return super.getWidth();
   }

   @Override
   public double getHeight() {
      return super.getHeight();
   }

   public ListView<T> getListView() {
      return this.listView;
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      if (super.keyTyped(n, n2, n3)) {
         return true;
      }

      if (this.getWindow().isFocused() && this.listView.getSelectedItem() != null) {
         switch (n) {
            case 261:
               this.remove(this.listView.getSelectedItem());
               if (this.this$0.deleteCallback != null) {
                  this.this$0.deleteCallback.accept(this.listView.getSelectedItem());
               }

               return true;
            case 262:
            case 263:
            default:
               break;
            case 264:
               int n4;
               int n5 = n4 = this.getContent().indexOf(this.listView.getSelectedItem());
               int size = this.getContent().size();
               if (n5 < size - 1) {
                  ListView listView2 = this.listView;
                  List list = this.getContent();
                  listView2.setSelectedItem((ListItemContent)list.get(n4 + 1));
               }

               return true;
            case 265:
               int n6;
               if ((n6 = this.getContent().indexOf(this.listView.getSelectedItem())) > 0) {
                  ListView listView3 = this.listView;
                  List list2 = this.getContent();
                  listView3.setSelectedItem((ListItemContent)list2.get(n6 - 1));
               }

               return true;
         }
      }

      return false;
   }
}
