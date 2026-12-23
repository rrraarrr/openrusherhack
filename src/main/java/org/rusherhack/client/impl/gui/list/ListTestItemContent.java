package org.rusherhack.client.impl.gui.list;
import org.rusherhack.client.impl.gui.window.ListTestWindow;

import java.util.Random;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.content.ListItemContent;
import org.rusherhack.client.api.ui.window.view.ListView;
import org.rusherhack.client.api.ui.window.view.ListView$Column;

public final class ListTestItemContent extends ListItemContent {
   public final int year;
   public String name;
   public final ListTestWindow window;

   public String getName() {
      return this.name;
   }

   @Override
   public String getAsString(ListView$Column column) {
      if (column == this.window.nameColumn) {
         return this.getName();
      } else {
         return column == this.window.yearColumn ? String.valueOf(this.year) : null;
      }
   }

   public ListTestItemContent(Window window, Window window2, ListView listView) {
      super(window2, listView);
      this.window = (ListTestWindow)window;
      this.year = 1990 + new Random().nextInt(50);
   }
}
