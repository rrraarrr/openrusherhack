package org.rusherhack.client.api.feature.window;

import java.util.ArrayList;
import java.util.List;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.ui.window.content.WindowContent;
import org.rusherhack.client.api.ui.window.view.SimpleView;
import org.rusherhack.client.api.ui.window.view.SimpleView$Alignment;
import org.rusherhack.client.api.ui.window.view.WindowView;

public abstract class PopupWindow extends Window {
   public WindowView rootView;
   public final List<WindowContent> content;

   @Override
   public WindowView getRootView() {
      return this.rootView;
   }

   @Override
   public void onClose() {
      RusherHackAPI.getWindowManager().closePopup(this);
   }

   public PopupWindow(String str, Window window, double d, double d2) {
      super(
         str,
         (window != null ? window.getX() + window.getWidth() / 2.0 : Globals.mc.getWindow().getGuiScaledWidth() / RusherHackAPI.getThemeManager().getWindowHandler().getScale() / 2.0F) - d / 2.0,
         (window != null ? window.getY() + window.getHeight() / 2.0 : Globals.mc.getWindow().getGuiScaledHeight() / RusherHackAPI.getThemeManager().getWindowHandler().getScale() / 2.0F) - d2 / 2.0,
         d,
         d2
      );
      this.content = new ArrayList<>();
      SimpleView simpleView = new SimpleView(this, this.content);
      simpleView.setAlignment(SimpleView$Alignment.CENTER);
      this.rootView = simpleView;
   }

   public void addContent(WindowContent windowContent) {
      this.content.add(windowContent);
   }

   @Override
   public boolean shouldSerialize(boolean flag) {
      return false;
   }
}
