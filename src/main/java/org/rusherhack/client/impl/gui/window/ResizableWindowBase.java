package org.rusherhack.client.impl.gui.window;

import java.util.ArrayList;
import java.util.List;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.window.ResizeableWindow;
import org.rusherhack.client.api.ui.window.content.ComboContent;
import org.rusherhack.client.api.ui.window.content.ComboContent$AnchorSide;
import org.rusherhack.client.api.ui.window.content.WindowContent;
import org.rusherhack.client.api.ui.window.content.component.ButtonComponent;
import org.rusherhack.client.api.ui.window.content.component.CheckBoxComponent;
import org.rusherhack.client.api.ui.window.content.component.ComboBoxComponent;
import org.rusherhack.client.api.ui.window.content.component.TextComponent;
import org.rusherhack.client.api.ui.window.content.component.TextFieldComponent;
import org.rusherhack.client.api.ui.window.context.ContextAction;
import org.rusherhack.client.api.ui.window.view.ScrollableView;
import org.rusherhack.client.api.ui.window.view.WindowView;

public final class ResizableWindowBase extends ResizeableWindow {
   private final List<WindowContent> windowContentList = new ArrayList<>();
   private final ScrollableView scrollableView = new ScrollableView(this, this.windowContentList);

   @Override
   public WindowView getRootView() {
      return this.scrollableView;
   }

   public ResizableWindowBase(String str, double d, double d2) {
      super(str, d, d2);
      this.scrollableView
         .setContextMenu(
            List.of(
               new ContextAction("Scroll Up", () -> this.scrollableView.getScrollbar().setScrollOffset(0.0)),
               new ContextAction("Scroll Down", () -> this.scrollableView.getScrollbar().scroll(100.0, false))
            )
         );
      ArrayList list = new ArrayList();
      list.add(new ContextAction("Test1", () -> System.out.println("Test")));
      list.add(new ContextAction("Test2", () -> System.out.println("Test")));
      this.windowContentList.add(new ButtonComponent(this, "Test", 100.0, 20.0, () -> System.out.println("Test is a cool test")));
      this.windowContentList.add(new CheckBoxComponent(this, "Checkbox", false));
      List list2 = this.windowContentList;
      String[] strings = new String[]{"Test1", null, null, null, null, null, null, null};
      strings[1] = "Test2";
      strings[2] = "Test3";
      strings[3] = "Test4";
      strings[4] = "Test5";
      strings[5] = "Test6";
      strings[6] = "Test7";
      strings[7] = "Test8";
      list2.add(new ComboBoxComponent(this, strings, System.out::println));
      this.windowContentList.add(new TextFieldComponent(this, "Username", 100.0, false));
      ComboContent comboContent = new ComboContent(this);
      TextFieldComponent textFieldComponent = new TextFieldComponent(this, "Password", 100.0, true);
      ButtonComponent buttonComponent = new ButtonComponent(this, "Login", () -> RusherHackAPI.getWindowManager().popupWindow(new TestPopup()));
      comboContent.addContent(textFieldComponent);
      comboContent.addContent(buttonComponent, ComboContent$AnchorSide.RIGHT);
      this.windowContentList.add(comboContent);
      int n = 0;

      for (int i = n; i < 25; i = n) {
         TextComponent textComponent = new TextComponent(this);
         textComponent.setContextMenu(list);
         textComponent.setText("Hello window! " + n);
         n++;
         this.windowContentList.add(textComponent);
      }
   }
}
