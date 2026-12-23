package org.rusherhack.client.impl.gui.window;
import org.rusherhack.client.impl.gui.list.ListTestItemContent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.rusherhack.client.api.feature.window.ResizeableWindow;
import org.rusherhack.client.api.ui.window.content.component.ParagraphComponent;
import org.rusherhack.client.api.ui.window.view.ListView;
import org.rusherhack.client.api.ui.window.view.ListView$Column;
import org.rusherhack.client.api.ui.window.view.TabbedView;
import org.rusherhack.client.api.ui.window.view.WindowView;

public final class ListTestWindow extends ResizeableWindow {
   private final ListView<ListTestItemContent> listView;
   private final TabbedView tabbedView;
   public final ListView$Column nameColumn;
   public final List<ListTestItemContent> listTestItemContentList = new ArrayList<>();
   public final ListView$Column yearColumn;

   @Override
   public WindowView getRootView() {
      return this.tabbedView;
   }

   public ListTestWindow() {
      super("ListTest", 300.0, 300.0, 300.0, 200.0);
      this.listView = new ListView<>("ExampleList", this, this.listTestItemContentList);
      this.nameColumn = this.listView.addColumn("Name");
      this.yearColumn = this.listView.addColumn("Year", Comparator.comparingInt(a -> a.year), 0.4);

      for (int i = 0; i < 30; ) {
         ListTestItemContent listTestItemContent;
         (listTestItemContent = new ListTestItemContent(this, this, this.listView)).name = "Example " + i;
         i++;
         this.listTestItemContentList.add(listTestItemContent);
      }

      ArrayList list;
      (list = new ArrayList()).add(this.listView);
      list.add(new ParagraphComponent(this, "This is some persistent content that is rendered below the listview"));
      this.tabbedView = new TabbedView(this, list);
   }
}
