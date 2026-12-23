package org.rusherhack.client.impl.gui.window;

import org.rusherhack.client.api.feature.window.PopupWindow;
import org.rusherhack.client.api.ui.window.content.component.TextComponent;
import org.rusherhack.client.api.ui.window.view.SimpleView;

public final class TestPopup extends PopupWindow {
   public TestPopup() {
      super("POPUP!", null, 150.0, 50.0);
      ((SimpleView)this.getRootView()).setTopPadding(20.0);
      this.addContent(new TextComponent(this, "this is a popup!"));
   }
}
