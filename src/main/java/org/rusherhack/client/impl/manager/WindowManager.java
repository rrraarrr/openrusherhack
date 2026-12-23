package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.gui.screen.AltConfirmScreen;
import org.rusherhack.client.impl.gui.window.AltManagerWindow;
import org.rusherhack.client.impl.gui.window.ConfigsWindow;
import org.rusherhack.client.impl.gui.console.ConsoleWindow;
import org.rusherhack.client.impl.gui.window.RelationsWindow;
import org.rusherhack.client.impl.gui.window.WaypointsWindow;
import org.rusherhack.client.impl.gui.screen.WindowsScreen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.config.JsonConfiguration;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.system.IWindowManager;
import org.rusherhack.client.api.ui.window.WindowHandlerBase;
import org.rusherhack.core.serialize.JsonSerializable;

public final class WindowManager implements IWindowManager, JsonSerializable {
   private final Set<Window> windowSet;
   private final JsonConfiguration jsonConfiguration;

   public WindowManager() {
      super();

      this.jsonConfiguration = JsonConfiguration.createConfiguration("windows", "layout");
      this.windowSet = Collections.synchronizedSet(new LinkedHashSet<>());
      this.registerWindow(new ConsoleWindow());
      this.registerWindow(new AltManagerWindow());
      this.registerWindow(new WaypointsWindow());
      this.registerWindow(new RelationsWindow());
      this.registerWindow(new ConfigsWindow());
      RusherHackClient.rusherHackClient.getConfigManager().registerConfig(this.jsonConfiguration, this);
   }

   @Override
   public Optional<Window> getFeature(String str) {
      Iterator it = this.windowSet.iterator();

      while (it.hasNext()) {
         String[] strings;
         Window window;
         int n = (strings = (window = (Window)it.next()).getAliases()).length;

         for (int i = 0; i < n; i++) {
            if (strings[i].equalsIgnoreCase(str)) {
               return Optional.of(window);
            }
         }
      }

      return Optional.empty();
   }

   @Override
   public void popupWindow(Window window) {
      if (!(Globals.mc.screen instanceof WindowsScreen)) {
         Globals.mc.setScreen(new AltConfirmScreen(window, Globals.mc.screen));
      }

      this.moveToTop(window);
   }

   public boolean fromJson(JsonElement element) {
      if (!element.isJsonArray()) {
         return false;
      }

      Iterator it = element.getAsJsonArray().iterator();

      label25:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            JsonElement element2;
            if ((element2 = (JsonElement)it.next()).isJsonObject()) {
               JsonObject json;
               String str = (json = element2.getAsJsonObject()).get("name").getAsString();
               Optional opt;
               if ((opt = this.getFeature(str)).isPresent()) {
                  ((Window)opt.get()).deserialize(json);
               }
               continue label25;
            }
         }

         return true;
      }
   }

   @Override
   public WindowHandlerBase getWindowHandler() {
      return RusherHackClient.rusherHackClient.getThemeManager().getWindowHandler();
   }

   public void registerWindow(Window window) {
      this.windowSet.add(window);
      RusherHackClient.rusherHackClient.getRusherHackRegistry().register(window);
   }

   @Override
   public void moveToTop(Window window) {
      if (Globals.mc.screen instanceof WindowsScreen) {
         this.windowSet.remove(window);
         this.windowSet.add(window);
         Iterator it = this.windowSet.iterator();

         while (it.hasNext()) {
            Window window2;
            if ((window2 = (Window)it.next()) != window) {
               window2.setFocused(false);
            }
         }
      }

      window.setFocused(true);
   }

   @Override
   public IFontRenderer getFontRenderer() {
      return RusherHackAPI.fonts().getWindowFontRenderer();
   }

   @Override
   public Iterable<Window> getFeatures() {
      return this.windowSet;
   }

   @Override
   public List<Window> getVisibleWindows() {
      Screen screen = Globals.mc.screen;
      return Globals.mc.screen instanceof AltConfirmScreen ? List.of(((AltConfirmScreen)screen).getWindow()) : IWindowManager.super.getVisibleWindows();
   }

   public JsonElement toJson() {
      JsonArray array = new JsonArray();
      Iterator it = this.windowSet.iterator();

      while (it.hasNext()) {
         Window window;
         if (!(window = (Window)it.next()).shouldSerialize(false)) {
         } else {
            array.add(window.serialize());
         }
      }

      return array;
   }

   @Override
   public void closePopup(Window window) {
      Screen screen = Globals.mc.screen;
      if (Globals.mc.screen instanceof AltConfirmScreen) {
         ((AltConfirmScreen)screen).onClose();
      } else {
         this.windowSet.remove(window);
      }
   }

   @Override
   public IRenderer2D getRenderer() {
      return RusherHackAPI.getRenderer2D();
   }
   public void registerFeature(org.rusherhack.client.api.feature.window.Window _a0) { this.registerWindow(_a0); }
   public com.google.gson.JsonElement serialize() { return this.toJson(); }
   public boolean deserialize(com.google.gson.JsonElement _a0) { return this.fromJson(_a0); }
}
