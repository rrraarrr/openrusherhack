package org.rusherhack.client.api.feature.window;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.command.ToggleableFeatureCommand;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.render.graphic.IGraphic;
import org.rusherhack.client.api.ui.ElementBase;
import org.rusherhack.client.api.ui.window.view.WindowView;
import org.rusherhack.core.bind.IBindable;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.feature.IFeatureConfigurable;
import org.rusherhack.core.interfaces.IDraggable;
import org.rusherhack.core.interfaces.IHideable;
import org.rusherhack.core.interfaces.IScrollable;
import org.rusherhack.core.interfaces.ITickable;
import org.rusherhack.core.interfaces.ITypeable;
import org.rusherhack.core.serialize.JsonSerializable;
import org.rusherhack.core.setting.Setting;

public abstract class Window
   extends ElementBase
   implements IFeatureConfigurable,
   Globals,
   IDraggable,
   IScrollable,
   ITypeable,
   ITickable,
   IHideable,
   IBindable,
   JsonSerializable {
   private final double defaultX;
   private final double defaultWidth;
   private double dragOffsetY;
   private final String name;
   private final double defaultY;
   private boolean focused;
   @Nullable
   private IGraphic icon = null;
   private final double defaultHeight;
   private boolean hidden;
   private String displayName;
   private final List<Setting<?>> settings = new ArrayList<>();
   private String description;
   public double width;
   private boolean dragging;
   private double dragOffsetX;
   public double height;

   private double snapToScale(double d) {
      float f;
      return (f = RusherHackAPI.getWindowManager().getWindowHandler().getScale()) <= 0.0F ? d : (float)Math.round(d * f) / f;
   }

   public Window(String str, double d, double d2) {
      this(str, 100.0, 100.0, d, d2);
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {
      this.getRootView().mouseReleased(d, d2, n);
   }

   public void setDescription(String str) {
      this.description = str;
   }

   @Override
   public boolean isHovered(double d, double d2) {
      return RusherHackAPI.getWindowManager().getWindowHandler().isElementHovered(this, d, d2);
   }

   public IRenderer2D getRenderer() {
      return RusherHackAPI.getWindowManager().getRenderer();
   }

   @Override
   public boolean reset() {
      this.setHidden(false);
      this.setX(this.defaultX);
      this.setY(this.defaultY);
      this.width = this.defaultWidth;
      this.height = this.defaultHeight;
      return true;
   }

   public void setDisplayName(String str) {
      this.displayName = str;
   }

   public boolean deserialize(JsonElement element) {
      if (!element.isJsonObject()) {
         return false;
      }

      JsonObject json;
      if ((json = element.getAsJsonObject()).has("x")) {
         this.setX(json.get("x").getAsDouble());
      }

      if (json.has("y")) {
         this.setY(json.get("y").getAsDouble());
      }

      if (json.has("hidden")) {
         this.setHidden(json.get("hidden").getAsBoolean());
      }

      if (json.has("focused")) {
         boolean flag;
         this.setFocused(flag = json.get("focused").getAsBoolean());
         if (flag) {
            RusherHackAPI.getWindowManager().moveToTop(this);
         }
      }

      if (json.has("settings")) {
         Iterator it = json.get("settings").getAsJsonArray().iterator();

         label38:
         while (true) {
            Iterator it2 = it;

            while (true) {
               if (!it2.hasNext()) {
                  break label38;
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

      return true;
   }

   public IFontRenderer getFontRenderer() {
      return RusherHackAPI.getWindowManager().getFontRenderer();
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.getRootView().mouseClicked(d, d2, n)) {
         return true;
      } else {
         return false;
      }
   }

   public boolean isFocused() {
      return this.focused;
   }

   @Override
   public void onKeybindEvent() {
      this.setHidden(false);
      RusherHackAPI.schedule(() -> RusherHackAPI.getWindowManager().moveToTop(this));
   }

   @Override
   public boolean charTyped(char ch) {
      return this.getRootView().charTyped(ch);
   }

   @Override
   public String getBindReference() {
      return String.format("feature_window_%s", new Object[]{this.getName().toLowerCase().replace(" ", "_")});
   }

   public void onClose() {
      this.setHidden(true);
   }

   public void setFocused(boolean flag) {
      if (!(this.focused = flag)) {
         this.getRootView().unfocus();
      }
   }

   public abstract WindowView getRootView();

   @Override
   public void mouseMoved(double d, double d2) {
      if (this.isDragging()) {
         this.setX(this.snapToScale(d - this.dragOffsetX));
         this.setY(this.snapToScale(d2 - this.dragOffsetY));
      }
   }

   @Override
   public String getReferenceKey() {
      return "feature.window." + IFeatureConfigurable.super.getReferenceKey();
   }

   @Override
   public List<Setting<?>> getSettings() {
      return this.settings;
   }

   public Window(String str, double d, double d2, double d3, double d4) {
      this.hidden = false;
      this.dragging = false;
      this.name = str.toLowerCase().replace(" ", "_");
      this.displayName = str;
      this.description = "";
      this.width = d3;
      this.height = d4;
      this.setX(d);
      this.setY(d2);
      this.defaultX = d;
      this.defaultY = d2;
      this.defaultWidth = d3;
      this.defaultHeight = d4;
      RusherHackAPI.getBindManager().register(this);
   }

   public JsonElement serialize() {
      JsonObject json = new JsonObject();
      json.addProperty("name", this.getName());
      json.addProperty("hidden", this.isHidden());
      json.addProperty("focused", this.isFocused());
      json.addProperty("x", this.getX());
      json.addProperty("y", this.getY());
      if (!this.settings.isEmpty()) {
         JsonArray array = new JsonArray();
         Iterator it = this.settings.iterator();

         while (it.hasNext()) {
            Setting setting;
            if ((setting = (Setting)it.next()).shouldSerialize(false)) {
               array.add(setting.serialize());
            }
         }

         json.add("settings", array);
      }

      return json;
   }

   public AbstractCommand createCommand() {
      return new ToggleableFeatureCommand(this);
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      return this.getRootView().keyTyped(n, n2, n3);
   }

   @Override
   public String getDescription() {
      return this.description;
   }

   @Override
   public double getHeight() {
      return this.height;
   }

   @Nullable
   public IGraphic getIcon() {
      return this.icon;
   }

   @Override
   public double getWidth() {
      return this.width;
   }

   public void setIcon(IGraphic graphic) {
      this.icon = graphic;
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public boolean isDragging() {
      return this.dragging;
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3) {
      this.getRootView().mouseScrolled(d, d2, d3);
      return false;
   }

   public void setHidden(boolean flag) {
      this.hidden = flag;
   }

   @Override
   public void tick() {
      this.getRootView().tick();
   }

   @Override
   public boolean isHidden() {
      return this.hidden;
   }

   public boolean renderIcon(double d, double d2, double d3, double d4) {
      if (this.icon != null) {
         this.getRenderer().drawGraphicRectangle(this.icon, d, d2, d3, d4);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public String getDisplayName() {
      return this.displayName;
   }

   public void setDragging(boolean flag, double d, double d2) {
      this.dragging = flag;
      this.dragOffsetX = d;
      this.dragOffsetY = d2;
   }
}
