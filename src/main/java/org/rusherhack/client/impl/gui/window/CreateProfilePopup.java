package org.rusherhack.client.impl.gui.window;
import org.rusherhack.client.impl.manager.ModuleManager;

import java.io.File;
import java.util.Iterator;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.feature.window.PopupWindow;
import org.rusherhack.client.api.ui.window.content.ComboContent;
import org.rusherhack.client.api.ui.window.content.component.ButtonComponent;
import org.rusherhack.client.api.ui.window.content.component.CheckBoxComponent;
import org.rusherhack.client.api.ui.window.content.component.TextComponent;
import org.rusherhack.client.api.ui.window.content.component.TextFieldComponent;
import org.rusherhack.client.api.ui.window.view.SimpleView;
import org.rusherhack.client.api.ui.window.view.WindowView;

public final class CreateProfilePopup extends PopupWindow {
   public CreateProfilePopup(ConfigsWindow configsWindow) {
      super("Create Profile", configsWindow, 130.0, 80.0);
      WindowView windowView = super.rootView;
      if (super.rootView instanceof SimpleView) {
         SimpleView simpleView;
         (simpleView = (SimpleView)windowView).setContentPadding(10.0);
      }

      ComboContent comboContent = new ComboContent(this);
      TextFieldComponent textFieldComponent = new TextFieldComponent(this, 100.0);
      comboContent.addContent(new TextComponent(this, "Name: "));
      comboContent.addContent(textFieldComponent);
      this.addContent(comboContent);
      CheckBoxComponent checkBoxComponent;
      this.addContent(checkBoxComponent = new CheckBoxComponent(this, "Copy Current", true));
      ButtonComponent buttonComponent = new ButtonComponent(this, "Create", () -> {
         CreateProfilePopup createProfilePopup = this;
         String str = textFieldComponent.getValue().replace(".json", "");
         Iterator it = RusherHackClient.rusherHackClient.getModuleManager().getConfigFiles().iterator();

         while (it.hasNext()) {
            if (((File)it.next()).getName().replace(".json", "").equalsIgnoreCase(str)) {
               return;
            }
         }

         ModuleManager moduleManager = RusherHackClient.rusherHackClient.getModuleManager();
         moduleManager.switchConfig(str, true);
         if (!checkBoxComponent.getValue()) {
            Iterator it2 = RusherHackClient.rusherHackClient.getModuleManager().getIModuleList().iterator();

            label30:
            while (true) {
               Iterator it3 = it2;

               while (true) {
                  if (!it3.hasNext()) {
                     break label30;
                  }

                  IModule module;
                  if (!(module = (IModule)it2.next()).getCategory().equals(ModuleCategory.CLIENT)) {
                     module.reset();
                     if (!module.getCategory().equals(ModuleCategory.CLIENT) && module instanceof ToggleableModule) {
                        ((ToggleableModule)module).setToggled(false);
                     }
                     break;
                  }

                  it3 = it2;
               }
            }
         }

         createProfilePopup.onClose();
      });
      this.addContent(buttonComponent);
   }
}
