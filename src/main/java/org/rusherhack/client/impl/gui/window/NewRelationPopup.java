package org.rusherhack.client.impl.gui.window;

import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.window.PopupWindow;
import org.rusherhack.client.api.ui.window.content.ComboContent;
import org.rusherhack.client.api.ui.window.content.ComboContent$AnchorSide;
import org.rusherhack.client.api.ui.window.content.component.ButtonComponent;
import org.rusherhack.client.api.ui.window.content.component.TextComponent;
import org.rusherhack.client.api.ui.window.content.component.TextFieldComponent;
import org.rusherhack.client.api.ui.window.view.SimpleView;
import org.rusherhack.client.api.ui.window.view.WindowView;

public final class NewRelationPopup extends PopupWindow {
   public NewRelationPopup(RelationsWindow relationsWindow, boolean flag) {
      super(String.format("New %s", flag ? "Friend" : "Enemy"), relationsWindow, 130.0, 50.0);

      WindowView windowView = super.rootView;
      if (super.rootView instanceof SimpleView) {
         SimpleView simpleView;
         (simpleView = (SimpleView)windowView).setContentPadding(5.0);
      }

      TextComponent textComponent = new TextComponent(this, "Username:");
      TextFieldComponent textFieldComponent = new TextFieldComponent(this, "", 100.0, false);
      ComboContent comboContent = new ComboContent(this);
      comboContent.addContent(textComponent);
      comboContent.addContent(textFieldComponent, ComboContent$AnchorSide.RIGHT);
      ButtonComponent buttonComponent;
      (buttonComponent = new ButtonComponent(this, "Add", () -> {
         NewRelationPopup newRelationPopup;
         if (flag && !RusherHackAPI.getRelationManager().isFriend(textFieldComponent.getValue())) {
            RusherHackClient.rusherHackClient.getRelationManager().addFriend(textFieldComponent.getValue());
            newRelationPopup = this;
         } else {
            if (!flag && !RusherHackAPI.getRelationManager().isEnemy(textFieldComponent.getValue())) {
               RusherHackClient.rusherHackClient.getRelationManager().addEnemy(textFieldComponent.getValue());
            }

            newRelationPopup = this;
         }

         newRelationPopup.onClose();
      })).setPredicate(a -> {
         if (!textFieldComponent.getValue().isEmpty()) {
            return true;
         } else {
            return false;
         }
      });
      this.addContent(comboContent);
      this.addContent(buttonComponent);
   }
}
