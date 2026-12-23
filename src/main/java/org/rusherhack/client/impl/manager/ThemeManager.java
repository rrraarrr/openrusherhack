package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.gui.panel.ClassicTheme;
import org.rusherhack.client.impl.gui.screen.ClickGuiScreen;
import org.rusherhack.client.impl.gui.dock.HudEditorDock;
import org.rusherhack.client.impl.gui.screen.HudEditorScreen;
import org.rusherhack.client.impl.gui.screen.RusherHackScreen;
import org.rusherhack.client.impl.gui.screen.WindowsScreen;
import org.rusherhack.client.impl.util.enums.DockSide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.config.Configuration;
import org.rusherhack.client.api.config.JsonConfiguration;
import org.rusherhack.client.api.events.internal.EventRusherHack$PostInit;
import org.rusherhack.client.api.ui.hud.HudHandlerBase;
import org.rusherhack.client.api.ui.panel.PanelHandlerBase;
import org.rusherhack.client.api.ui.theme.ITheme;
import org.rusherhack.client.api.ui.theme.IThemeManager;
import org.rusherhack.client.api.ui.window.WindowHandlerBase;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.serialize.ISerializable;

public final class ThemeManager implements IThemeManager {
   private WindowsScreen windowsScreen;
   private ITheme hudTheme;
   private ITheme clickGuiTheme;
   private HudEditorDock hudEditorDock;
   private final ClassicTheme classicTheme;
   private HudEditorScreen hudEditorScreen;
   private ITheme windowsTheme;
   private final HashMap<ITheme, JsonConfiguration> iThemeMap;
   private final List<RusherHackScreen> rusherHackScreenList;
   private ClickGuiScreen clickGuiScreen;

   public void setHudTheme(ITheme theme) {
      this.hudTheme = theme;
   }

   public Set<ITheme> getThemes() {
      return this.iThemeMap.keySet();
   }

   @Subscribe(priority = 10)
   private void onRusherHackPostInit(EventRusherHack$PostInit postInit) {

      for (Iterator it = this.iThemeMap.entrySet().iterator(); it.hasNext(); ) {
         Entry entry = (Entry)it.next();
         RusherHackClient.rusherHackClient.getConfigManager().registerConfig((Configuration)entry.getValue(), (ISerializable<?>)entry.getKey());
      }

      this.rusherHackScreenList.clear();
      this.registerScreen(this.getOrCreateClickGuiScreen());
      this.registerScreen(this.getOrCreateHudEditorScreen());
      this.registerScreen(this.getOrCreateWindowsScreen());
      this.hudEditorDock = new HudEditorDock(3);
      this.hudEditorDock.setDockSide(DockSide.RIGHT);
   }

   @Override
   public ITheme getWindowsTheme() {
      return this.windowsTheme;
   }

   public void setWindowsTheme(ITheme theme) {
      this.windowsTheme = theme;
   }

   @Override
   public HudHandlerBase getHudHandler() {
      return this.hudTheme.getHudHandler();
   }

   public ThemeManager() {
      super();

      this.classicTheme = new ClassicTheme();
      this.iThemeMap = new HashMap<>();
      this.clickGuiTheme = this.classicTheme;
      this.hudTheme = this.classicTheme;
      this.windowsTheme = this.classicTheme;
      this.rusherHackScreenList = new ArrayList<>();
      this.clickGuiScreen = null;
      this.hudEditorScreen = null;
      this.windowsScreen = null;
      this.hudEditorDock = null;
      this.registerTheme(this.classicTheme);
      RusherHackClient.eventBus.subscribe(this);
   }

   public ClickGuiScreen getOrCreateClickGuiScreen() {
      if (this.clickGuiScreen == null) {
         this.clickGuiScreen = new ClickGuiScreen();
      }

      return this.clickGuiScreen;
   }

   public List<RusherHackScreen> getRusherHackScreenList() {
      return this.rusherHackScreenList;
   }

   @Override
   public PanelHandlerBase<?> getClickGuiHandler() {
      return this.clickGuiTheme.getClickGuiHandler();
   }

   public Configuration getThemeConfig(ITheme theme) {
      return this.iThemeMap.get(theme);
   }

   public void setClickGuiTheme(ITheme theme) {
      this.clickGuiTheme = theme;
   }

   @Override
   public ITheme getHudTheme() {
      return this.hudTheme;
   }

   @Override
   public WindowHandlerBase getWindowHandler() {
      return this.windowsTheme.getWindowHandler();
   }

   public void registerScreen(RusherHackScreen rusherHackScreen) {
      this.rusherHackScreenList.add(rusherHackScreen);
      RusherHackAPI.getRegistry().register(rusherHackScreen);
   }

   public WindowsScreen getOrCreateWindowsScreen() {
      if (this.windowsScreen == null) {
         this.windowsScreen = new WindowsScreen();
      }

      return this.windowsScreen;
   }

   public HudEditorScreen getOrCreateHudEditorScreen() {
      if (this.hudEditorScreen == null) {
         this.hudEditorScreen = new HudEditorScreen();
      }

      return this.hudEditorScreen;
   }

   @Override
   public ITheme getDefaultTheme() {
      return this.classicTheme;
   }

   @Override
   public ITheme getClickGuiTheme() {
      return this.clickGuiTheme;
   }

   @Override
   public void registerTheme(ITheme theme) {
      JsonConfiguration jsonConfiguration = JsonConfiguration.createConfiguration("themes", theme.getName());
      this.iThemeMap.put(theme, jsonConfiguration);
   }

   public HudEditorDock getHudEditorDock() {
      return this.hudEditorDock;
   }
   public org.rusherhack.client.impl.gui.screen.HudEditorScreen getHudEditorScreen() { return this.getOrCreateHudEditorScreen(); }
   public org.rusherhack.client.impl.gui.screen.ClickGuiScreen getClickGuiScreen() { return this.getOrCreateClickGuiScreen(); }
   public org.rusherhack.client.impl.gui.screen.WindowsScreen getWindowsScreen() { return this.getOrCreateWindowsScreen(); }
}
