package org.rusherhack.client.impl.module.client;
import org.rusherhack.client.impl.manager.ThemeManager;
import org.rusherhack.client.impl.setting.ThemeSettingGroup;
import org.rusherhack.client.impl.module.client.ClickGUI;
import org.rusherhack.client.impl.module.client.Windows;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import java.util.Iterator;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.GenericWaitingScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.internal.EventKeybindPress;
import org.rusherhack.client.api.events.internal.EventRusherHack$PostInit;
import org.rusherhack.client.api.feature.module.Module;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.theme.ITheme;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;

public final class ThemeModule extends Module {
   public final StringSetting hud;
   private final BooleanSetting openAnywhere;
   public final StringSetting windows;
   public static ThemeModule INSTANCE;
   public final StringSetting clickGui = new StringSetting("ClickGui", "Classic").onChange(a -> {
      String str = a;
      Setting[] settings = new Setting[0];
      ThemeManager themeManager;
      Iterator it = (themeManager = RusherHackClient.rusherHackClient.getThemeManager()).getThemes().iterator();

      while (it.hasNext()) {
         ITheme theme;
         if ((theme = (ITheme)it.next()).getName().equalsIgnoreCase(str)) {
            themeManager.setClickGuiTheme(theme);
            return;
         }
      }
   });

   @Subscribe(stage = Stage.PRE)
   private void onKeybindPress(EventKeybindPress event) {
      if ((Boolean)this.openAnywhere.getValue()) {
         if (Globals.mc.screen instanceof TitleScreen
            || Globals.mc.screen instanceof OptionsScreen
            || Globals.mc.screen instanceof OptionsSubScreen && !(Globals.mc.screen instanceof KeyBindsScreen)
            || Globals.mc.screen instanceof PauseScreen
            || Globals.mc.screen instanceof ProgressScreen
            || Globals.mc.screen instanceof LevelLoadingScreen
            || Globals.mc.screen instanceof GenericWaitingScreen
            || Globals.mc.screen instanceof GenericMessageScreen
            || Globals.mc.screen instanceof DisconnectedScreen
            || Globals.mc.screen instanceof DeathScreen
            || Globals.mc.screen instanceof ConnectScreen
            || Globals.mc.screen instanceof SelectWorldScreen
            || Globals.mc.screen instanceof JoinMultiplayerScreen) {
            Object2ObjectMap object2ObjectMap = RusherHackClient.rusherHackClient.getBindManager().getBindRegistry();
            if (event.doesMatch((IKey)object2ObjectMap.get(ClickGUI.INSTANCE))) {
               ClickGUI.INSTANCE.onKeybindEvent();
            } else if (event.doesMatch((IKey)object2ObjectMap.get(Windows.INSTANCE))) {
               Windows.INSTANCE.onKeybindEvent();
            } else {
               for (Window window : RusherHackClient.rusherHackClient.getWindowManager().getFeatures()) {
                  if (event.doesMatch((IKey)object2ObjectMap.get(window))) {
                     Windows.INSTANCE.onKeybindEvent();
                     window.onKeybindEvent();
                     return;
                  }
               }
            }
         }
      }
   }

   @Subscribe(priority = 10)
   private void onRusherHackPostInit(EventRusherHack$PostInit postInit) {
      Iterator it = RusherHackClient.rusherHackClient.getThemeManager().getThemes().iterator();

      while (it.hasNext()) {
         ITheme theme;
         if ((theme = (ITheme)it.next()).getClickGuiHandler() != null) {
            this.clickGui.addOptions(new String[]{theme.getName()});
         }

         if (theme.getHudHandler() != null) {
            this.hud.addOptions(new String[]{theme.getName()});
         }

         if (theme.getWindowHandler() != null) {
            this.windows.addOptions(new String[]{theme.getName()});
         }

         ThemeSettingGroup themeSettingGroup = new ThemeSettingGroup(this, theme.getName());

         for (Iterator it2 = theme.getSettings().iterator(); it2.hasNext(); ) {
            Setting setting = (Setting)it2.next();
            themeSettingGroup.addSubSettings(new Setting[]{setting});
         }

         this.registerSettings(new Setting[]{themeSettingGroup});
         theme.initialize();
      }
   }

   public ThemeModule() {
      super("Theme", "Control the look and feel of RusherHack", ModuleCategory.CLIENT);
      this.hud = new StringSetting("Hud", "Classic").onChange(a -> {
         String str = a;
         Setting[] settings = new Setting[0];
         ThemeManager themeManager;
         Iterator it = (themeManager = RusherHackClient.rusherHackClient.getThemeManager()).getThemes().iterator();

         while (it.hasNext()) {
            ITheme theme;
            if ((theme = (ITheme)it.next()).getName().equalsIgnoreCase(str)) {
               themeManager.setHudTheme(theme);
               return;
            }
         }
      });
      this.windows = new StringSetting("Windows", "Classic").onChange(a2 -> {
         String str2 = a2;
         Setting[] settings2 = new Setting[0];
         ThemeManager themeManager2;
         Iterator it2 = (themeManager2 = RusherHackClient.rusherHackClient.getThemeManager()).getThemes().iterator();

         while (it2.hasNext()) {
            ITheme theme2;
            if ((theme2 = (ITheme)it2.next()).getName().equalsIgnoreCase(str2)) {
               themeManager2.setWindowsTheme(theme2);
               return;
            }
         }
      });
      this.openAnywhere = new BooleanSetting("OpenAnywhere", "Adds the ability to open theme GUIs from any screen. Even the main menu!", true);
      INSTANCE = this;
      this.registerSettings(this.clickGui, this.hud, this.windows, this.openAnywhere);
   }
}
