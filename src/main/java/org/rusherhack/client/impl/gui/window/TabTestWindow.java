package org.rusherhack.client.impl.gui.window;

import java.util.ArrayList;
import java.util.List;
import org.rusherhack.client.api.feature.window.ResizeableWindow;
import org.rusherhack.client.api.ui.window.content.WindowContent;
import org.rusherhack.client.api.ui.window.content.component.ParagraphComponent;
import org.rusherhack.client.api.ui.window.content.component.TextComponent;
import org.rusherhack.client.api.ui.window.context.ContextAction;
import org.rusherhack.client.api.ui.window.view.ScrollableView;
import org.rusherhack.client.api.ui.window.view.SimpleView;
import org.rusherhack.client.api.ui.window.view.TabbedView;
import org.rusherhack.client.api.ui.window.view.WindowView;

public final class TabTestWindow extends ResizeableWindow {
   private final List<WindowContent> windowContentList = new ArrayList<>();
   private final TabbedView tabbedView = new TabbedView(this, this.windowContentList);

   public TabTestWindow() {
      super("Tab Test", 200.0, 100.0, 200.0, 150.0);
      ArrayList list = new ArrayList();
      list.add(new ContextAction("Inner Text", () -> System.out.println("Test")));
      ArrayList list2 = new ArrayList();
      int n = 0;

      for (int i = n; i < 100; i = n) {
         TextComponent textComponent = new TextComponent(this, "Hello world! " + n);
         n++;
         textComponent.setContextMenu(list);
         list2.add(textComponent);
      }

      ArrayList list3 = new ArrayList();
      list3.add(new ContextAction("ScrollC", () -> System.out.println("Test")));
      ScrollableView scrollableView = new ScrollableView("Scrollable Text", this, list2);
      SimpleView simpleView = new SimpleView("Simple view", this, List.of(new TextComponent(this, "this is a different tab")));
      scrollableView.setContextMenu(list3);
      this.windowContentList.add(scrollableView);
      this.windowContentList.add(simpleView);
      ArrayList list4 = new ArrayList();
      list4.add(new ContextAction("TextC", () -> System.out.println("Test")));
      ParagraphComponent paragraphComponent = new ParagraphComponent(this, "this is an example of persistent content");
      paragraphComponent.setContextMenu(list4);
      this.windowContentList.add(paragraphComponent);
      this.windowContentList.add(new ParagraphComponent(this, "it will always be rendered no matter the tab"));
   }

   @Override
   public WindowView getRootView() {
      return this.tabbedView;
   }
}
