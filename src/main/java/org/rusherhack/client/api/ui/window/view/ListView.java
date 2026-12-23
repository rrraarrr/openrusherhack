package org.rusherhack.client.api.ui.window.view;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.content.ListItemContent;

public class ListView<T extends ListItemContent> extends WindowView {
   public T selectedItem;
   public Consumer<T> deleteCallback;
   @Nullable
   public ListView$Column sortColumn;
   public final List<ListView$Column> columns = new ArrayList<>();
   public final ListView$ListItemView itemView;
   public final List<T> items;
   public boolean sortAscending;

   public ListView(String str, Window window, List<T> list) {
      super(str, window, new ArrayList<>());
      this.sortColumn = null;
      this.sortAscending = true;
      this.selectedItem = null;
      this.deleteCallback = null;
      this.items = list;
      this.itemView = new ListView$ListItemView(this, window, this, this.items);
      this.add(this.itemView);
   }

   public List<ListView$Column> getColumns() {
      return this.columns;
   }

   public void setDeleteCallback(Consumer<T> consumer) {
      this.deleteCallback = consumer;
   }

   public ListView$Column addColumn(String str, Comparator<T> comparator, double d) {
      ListView$Column column = new ListView$Column(this, str, comparator, d);
      this.columns.add(column);
      return column;
   }

   @Nullable
   public T getSelectedItem() {
      return this.selectedItem;
   }

   public void resort() {
      if (this.sortColumn != null) {
         Comparator comparator = this.sortColumn.getComparator();
         if (this.sortAscending) {
            this.items.sort(comparator);
         } else {
            this.items.sort(comparator.reversed());
         }
      }
   }

   public ListView$Column addColumn(String str) {
      ListView$Column column = new ListView$Column(this, str);
      this.columns.add(column);
      return column;
   }

   public void sortByColumn(ListView$Column column) {
      ListView listView;
      if (this.sortColumn == column) {
         boolean flag = !this.sortAscending;

         this.sortAscending = flag;
         listView = this;
      } else {
         listView = this;
         this.sortColumn = column;
         this.sortAscending = true;
      }

      listView.resort();
   }

   @Override
   public void renderViewContent(double d, double d2) {
      this.getViewHandler().handleRenderViewContent(this.itemView, d, d2);
   }

   @Nullable
   public ListView$Column getSortColumn() {
      return this.sortColumn;
   }

   public double getColumnWidth(ListView$Column column) {
      return column.widthRatio / this.getColumns().stream().mapToDouble(a -> a.widthRatio).sum() * this.getViewWidth();
   }

   public ListView$ListItemView getItemView() {
      return this.itemView;
   }

   public void setSelectedItem(ListItemContent listItemContent) {
      this.selectedItem = (T)listItemContent;
   }

   public ListView$Column addColumn(String str, double d) {
      ListView$Column column = new ListView$Column(this, str, d);
      this.columns.add(column);
      return column;
   }

   public boolean isSortAscending() {
      return this.sortAscending;
   }
}
