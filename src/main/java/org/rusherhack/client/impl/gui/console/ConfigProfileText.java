package org.rusherhack.client.impl.gui.console;
import org.rusherhack.client.impl.gui.window.ConfigsWindow;

import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.content.component.TextComponent;

public final class ConfigProfileText extends TextComponent {

   public ConfigProfileText(ConfigsWindow configsWindow, Window window) {
      super(window);
   }

   @Override
   public String getText() {
      return "Current Profile: " + RusherHackClient.rusherHackClient.getModuleManager().getConfigName();
   }
}
