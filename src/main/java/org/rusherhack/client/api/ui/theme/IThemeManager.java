package org.rusherhack.client.api.ui.theme;

import net.minecraft.client.gui.screens.Screen;
import org.rusherhack.client.api.ui.hud.HudHandlerBase;
import org.rusherhack.client.api.ui.panel.PanelHandlerBase;
import org.rusherhack.client.api.ui.window.WindowHandlerBase;

public interface IThemeManager {
   ITheme getDefaultTheme();

   void registerTheme(ITheme theme);

   Screen getClickGuiScreen();

   Screen getWindowsScreen();

   default PanelHandlerBase<?> getClickGuiHandler() {
      return this.getClickGuiTheme().getClickGuiHandler();
   }

   ITheme getHudTheme();

   @Deprecated
   default ITheme getCurrentTheme() {
      return this.getClickGuiTheme();
   }

   default HudHandlerBase getHudHandler() {
      return this.getHudTheme().getHudHandler();
   }

   default WindowHandlerBase getWindowHandler() {
      return this.getWindowsTheme().getWindowHandler();
   }

   ITheme getWindowsTheme();

   Screen getHudEditorScreen();

   ITheme getClickGuiTheme();
}
