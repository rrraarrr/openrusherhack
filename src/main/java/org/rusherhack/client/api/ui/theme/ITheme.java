package org.rusherhack.client.api.ui.theme;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.Iterator;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.ui.hud.HudHandlerBase;
import org.rusherhack.client.api.ui.panel.PanelHandlerBase;
import org.rusherhack.client.api.ui.window.WindowHandlerBase;
import org.rusherhack.core.feature.IFeatureConfigurable;
import org.rusherhack.core.serialize.JsonSerializable;
import org.rusherhack.core.setting.Setting;

public interface ITheme extends IFeatureConfigurable, JsonSerializable {
   default boolean deserialize(JsonElement element) {
      if (element.isJsonObject() && !element.isJsonNull()) {
         JsonObject json;
         if ((json = element.getAsJsonObject()).has("settings")) {
            Iterator it = json.get("settings").getAsJsonArray().iterator();

            label43:
            while (true) {
               Iterator it2 = it;

               while (true) {
                  if (!it2.hasNext()) {
                     break label43;
                  }

                  JsonElement element2;
                  if ((element2 = (JsonElement)it.next()).isJsonObject()) {
                     String str = element2.getAsJsonObject().get("name").getAsString();
                     Setting setting;
                     if ((setting = this.getSetting(str)) != null) {
                        setting.deserialize(element2);
                     }
                     break;
                  }

                  it2 = it;
               }
            }
         }

         PanelHandlerBase panelHandlerBase = this.getClickGuiHandler();
         if (json.has("clickgui") && panelHandlerBase != null) {
            panelHandlerBase.deserialize(json.get("clickgui"));
         }

         HudHandlerBase hudHandlerBase;
         PanelHandlerBase panelHandlerBase2 = (hudHandlerBase = this.getHudHandler()) != null ? hudHandlerBase.getHudManagerPanel() : null;
         if (json.has("hudManager") && panelHandlerBase2 != null) {
            panelHandlerBase2.deserialize(json.get("hudManager"));
         }

         return true;
      } else {
         return false;
      }
   }

   @Nullable
   default WindowHandlerBase getWindowHandler() {
      return null;
   }

   default JsonElement serialize() {
      JsonObject json;
      (json = new JsonObject()).addProperty("name", this.getName());
      if (!this.getSettings().isEmpty()) {
         JsonArray array = new JsonArray();
         Iterator it = this.getSettings().iterator();

         while (it.hasNext()) {
            Setting setting = (Setting)it.next();
            array.add(setting.serialize());
         }

         json.add("settings", array);
      }

      PanelHandlerBase panelHandlerBase = this.getClickGuiHandler();
      HudHandlerBase hudHandlerBase;
      PanelHandlerBase panelHandlerBase2 = (hudHandlerBase = this.getHudHandler()) != null ? hudHandlerBase.getHudManagerPanel() : null;
      if (panelHandlerBase != null && panelHandlerBase.shouldSerialize(false)) {
         json.add("clickgui", panelHandlerBase.serialize());
      }

      if (panelHandlerBase2 != null && panelHandlerBase2.shouldSerialize(false)) {
         json.add("hudManager", panelHandlerBase2.serialize());
      }

      return json;
   }

   ColorSetting getColorSetting();

   @Nullable
   default PanelHandlerBase<?> getClickGuiHandler() {
      return null;
   }

   default Color getPrimaryColor() {
      return this.getColorSetting().getValue();
   }

   default void initialize() {
      PanelHandlerBase panelHandlerBase;
      if ((panelHandlerBase = this.getClickGuiHandler()) != null) {
         panelHandlerBase.initialize();
      }

      HudHandlerBase hudHandlerBase;
      if ((hudHandlerBase = this.getHudHandler()) != null) {
         hudHandlerBase.initialize();
      }

      WindowHandlerBase windowHandlerBase;
      if ((windowHandlerBase = this.getWindowHandler()) != null) {
         windowHandlerBase.initialize();
      }
   }

   @Nullable
   default HudHandlerBase getHudHandler() {
      return null;
   }
}
