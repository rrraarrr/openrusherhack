package org.rusherhack.client.impl.gui.window;
import org.rusherhack.client.impl.auth.AltAccount;

import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.window.PopupWindow;
import org.rusherhack.client.api.ui.window.content.ComboContent;
import org.rusherhack.client.api.ui.window.content.ComboContent$AnchorSide;
import org.rusherhack.client.api.ui.window.content.component.ButtonComponent;
import org.rusherhack.client.api.ui.window.content.component.TextComponent;
import org.rusherhack.client.api.ui.window.content.component.TextFieldComponent;
import org.rusherhack.client.api.ui.window.view.SimpleView;
import org.rusherhack.client.api.ui.window.view.WindowView;

public final class OfflineLoginPopup extends PopupWindow {

   public OfflineLoginPopup(AltManagerWindow altManagerWindow) {
      super("Offline Login", altManagerWindow, 150.0, 50.0);
      WindowView windowView = super.rootView;
      if (super.rootView instanceof SimpleView) {
         SimpleView simpleView;
         (simpleView = (SimpleView)windowView).setContentPadding(10.0);
      }

      TextComponent textComponent = new TextComponent(this, "Username: ");
      TextFieldComponent textFieldComponent;
      (textFieldComponent = new TextFieldComponent(this, 100.0)).setCharacterFilter(a -> {
         if (a != 32) {
            return true;
         } else {
            return false;
         }
      });
      ComboContent comboContent = new ComboContent(this);
      comboContent.addContent(textComponent, ComboContent$AnchorSide.LEFT);
      comboContent.addContent(textFieldComponent, ComboContent$AnchorSide.RIGHT);
      ButtonComponent buttonComponent = new ButtonComponent(this, "Login", () -> {
         String str;
         if (!(str = textFieldComponent.getValue()).isEmpty()) {
            RusherHackClient.rusherHackClient.getAltManager().loginAsync(new AltAccount(str, ""));
            this.onClose();
         }
      });
      this.addContent(comboContent);
      this.addContent(buttonComponent);
   }
}
