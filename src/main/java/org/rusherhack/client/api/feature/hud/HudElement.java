package org.rusherhack.client.api.feature.hud;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.Window;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.command.ToggleableFeatureCommand;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.ScaledElementBase;
import org.rusherhack.core.bind.IBindable;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.event.listener.EventListener;
import org.rusherhack.core.logging.ILoggable;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.setting.Setting;

public abstract class HudElement extends ScaledElementBase implements IHudElement, IBindable, EventListener, ILoggable, Globals {
   private double dragOffsetY;
   private boolean listening = false;
   public final ILogger logger;
   public HudElement$SnapPoint snapPoint;
   private final String name;
   private double dragOffsetX;
   public HudElement$Alignment alignment;
   private final List<Setting<?>> settings;
   private String description = "";
   private String displayName;
   public boolean dragging;

   @Override
   public IFontRenderer getFontRenderer() {
      return RusherHackAPI.fonts().getHudFontRenderer();
   }

   public void setStartX(double d) {
      switch (this.getAlignment().ordinal()) {
         case 0:
         case 1:
         case 3:
            this.setX(d);
            return;
         case 2:
         case 4:
            this.setX(d + this.getScaledWidth());
      }
   }

   public void setStartY(double d) {
      switch (this.getAlignment()) {
         case TOP_LEFT:
         case TOP_CENTER:
         case TOP_RIGHT:
            this.setY(d);
            return;
         case BOTTOM_LEFT:
         case BOTTOM_RIGHT:
            this.setY(d + this.getScaledHeight());
      }
   }

   public void setDescription(String str) {
      this.description = str;
   }

   @Override
   public boolean reset() {
      boolean flag = IHudElement.super.reset();
      this.setStartX(100.0);
      this.setStartY(100.0);
      return flag;
   }

   public double getStartX() {
      double x = this.getX();
      switch (this.getAlignment().ordinal()) {
         case 0:
         case 1:
         case 3:
            double d;
            return d = x + 0.0;
         case 2:
         case 4:
            x -= this.getScaledWidth();
         default:
            return x;
      }
   }

   @Override
   public String getName() {
      return this.name;
   }

   public HudElement(String str) {
      this.settings = new ArrayList<>();
      this.snapPoint = null;
      this.alignment = HudElement$Alignment.TOP_LEFT;
      this.dragging = false;
      this.dragOffsetX = 0.0;
      this.dragOffsetY = 0.0;
      this.name = this.displayName = str;
      this.logger = RusherHackAPI.createLogger(this.getName());
      super.setX(0.25);
      super.setY(0.25);
      RusherHackAPI.getBindManager().register(this);
   }

   public static HudElement$Alignment calculateAlignment(HudElement hudElement) {
      if (hudElement.snapPoint != null) {
         switch (hudElement.snapPoint) {
            case TOP_LEFT:
               return HudElement$Alignment.TOP_LEFT;
            case TOP_CENTER:
               return HudElement$Alignment.TOP_CENTER;
            case TOP_RIGHT:
               return HudElement$Alignment.TOP_RIGHT;
            case BOTTOM_LEFT:
               return HudElement$Alignment.BOTTOM_LEFT;
            case BOTTOM_RIGHT:
               return HudElement$Alignment.BOTTOM_RIGHT;
            default:
               throw new MatchException(null, null);
         }
      } else {
         return hudElement.getScaledHeight() > Globals.mc.getWindow().getGuiScaledHeight()
            ? hudElement.alignment
            : calculateAlignment(hudElement.getX(), hudElement.getStartY() + hudElement.getScaledHeight() / 2.0);
      }
   }

   @Override
   public void setToggled(boolean flag) {
      if (this.listening != flag) {
         try {
            if (flag) {
               this.onEnable();
            } else {
               this.onDisable();
            }
         } catch (Throwable e) {
            ILogger logger2 = this.getLogger();
            Object[] args = new Object[]{this.getName(), null};
            args[1] = e;
            logger2.error("Error while toggling hud element {0}", args);
         }
      }
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (n == 0) {
         this.dragOffsetX = d - this.getStartX();
         this.dragOffsetY = d2 - this.getStartY();
         this.dragging = true;
         this.snapPoint = null;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void onKeybindEvent() {
      this.toggle();
   }

   public static HudElement$Alignment calculateAlignment(double d, double d2) {
      Window window = Globals.mc.getWindow();
      boolean flag = d < window.getGuiScaledWidth() / 2.0F;

      boolean flag2 = flag;
      if (d2 <= window.getGuiScaledHeight() / 2.0F) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag3 = flag;
      if (flag2 && flag3) {
         return HudElement$Alignment.TOP_LEFT;
      } else if (flag2) {
         return HudElement$Alignment.BOTTOM_LEFT;
      } else {
         return flag3 ? HudElement$Alignment.TOP_RIGHT : HudElement$Alignment.BOTTOM_RIGHT;
      }
   }

   @Override
   public String getReferenceKey() {
      return "feature.hud_element." + IHudElement.super.getReferenceKey();
   }

   public JsonElement serialize() {
      JsonObject json = new JsonObject();
      json.addProperty("name", this.name);
      json.addProperty("toggled", this.listening);
      json.addProperty("x", super.getX());
      json.addProperty("y", super.getY());
      json.addProperty("snap", this.snapPoint != null ? this.snapPoint.name() : "null");
      json.addProperty("alignment", this.alignment != null ? this.alignment.name() : "null");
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

   public HudElement$SnapPoint getSnapPoint() {
      return this.snapPoint;
   }

   public boolean shouldUpdateAlignment() {
      return true;
   }

   @Override
   public boolean isListening() {
      return this.listening;
   }

   public AbstractCommand createCommand() {
      return new ToggleableFeatureCommand(this);
   }

   @Override
   public void onEnable() {
      this.listening = true;
   }

   @Override
   public ILogger getLogger() {
      return this.logger;
   }

   @Override
   public boolean isDragging() {
      return this.dragging;
   }

   public HudElement$Alignment getAlignment() {
      return this.alignment;
   }

   @Override
   public void setX(double d) {
      Window window = Globals.mc.getWindow();
      double d2 = d / window.getGuiScaledWidth();
      super.setX(d2);
   }

   @Override
   public boolean isToggled() {
      return this.listening;
   }

   @Override
   public String getDescription() {
      return this.description;
   }

   public double getStartY() {
      double y = this.getY();
      switch (this.getAlignment().ordinal()) {
         case 0:
         case 1:
         case 2:
            double d;
            return d = y + 0.0;
         case 3:
         case 4:
            y -= this.getScaledHeight();
         default:
            return y;
      }
   }

   @Override
   public String getDisplayName() {
      return this.displayName;
   }

   public void setSnapPoint(HudElement$SnapPoint snapPoint2) {
      this.snapPoint = snapPoint2;
   }

   @Override
   public String getBindReference() {
      return String.format("feature_hudelement_toggle_%s", new Object[]{this.getName().toLowerCase()});
   }

   public boolean deserialize(JsonElement element) {
      Object obj = null;
      if (element.isJsonObject() && !element.isJsonNull()) {
         JsonObject json;
         if ((json = element.getAsJsonObject()).has("name") && json.get("name").getAsString().equalsIgnoreCase(this.name)) {
            if (json.has("toggled")) {
               this.listening = json.get("toggled").getAsBoolean();
            }

            if (json.has("x")) {
               super.setX(json.get("x").getAsDouble());
            }

            if (json.has("y")) {
               super.setY(json.get("y").getAsDouble());
            }

            JsonObject json2;
            label89: {
               label88:
               if (json.has("snap")) {
                  String str = json.get("snap").getAsString();

                  try {
                     this.snapPoint = HudElement$SnapPoint.valueOf(str);
                  } catch (IllegalArgumentException e) {
                     this.snapPoint = null;
                     break label88;
                  }

                  json2 = json;
                  break label89;
               }

               json2 = json;
            }

            label81: {
               label103: {
                  String str2 = "alignment";
                  if (obj == null) {
                     if (!json2.has("alignment")) {
                        break label103;
                     }

                     json2 = json;
                     str2 = "alignment";
                  }

                  String str3 = json2.get(str2).getAsString();

                  try {
                     this.alignment = HudElement$Alignment.valueOf(str3);
                     break label81;
                  } catch (IllegalArgumentException e2) {
                     this.alignment = null;
                     if (obj == null) {
                        break label81;
                     }
                  }
               }

               this.alignment = calculateAlignment(this.getX(), this.getY());
            }

            boolean flag = json.has("settings");
            if (obj == null) {
               if (flag) {
                  Iterator it = json.get("settings").getAsJsonArray().iterator();

                  while (it.hasNext()) {
                     JsonElement element2;
                     JsonElement element3 = element2 = (JsonElement)it.next();
                     if (obj == null) {
                        boolean flag2 = element3.isJsonObject();
                        if (obj != null) {
                           return flag2;
                        }

                        if (!flag2) {
                           continue;
                        }

                        element3 = element2.getAsJsonObject().get("name");
                     }

                     String str4 = element3.getAsString();
                     Setting setting;
                     Setting setting2 = setting = this.getSetting(str4);
                     if (obj == null) {
                        if (setting2 == null) {
                           continue;
                        }

                        setting2 = setting;
                     }

                     setting2.deserialize(element2);
                     if (obj != null) {
                        break;
                     }
                  }
               }

               flag = true;
            }

            return flag;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public double getX() {
      int n = Globals.mc.getWindow().getGuiScaledWidth();
      return super.getX() * n;
   }

   @Override
   public double getY() {
      int n = Globals.mc.getWindow().getGuiScaledHeight();
      return super.getY() * n;
   }

   public void correctPosition(HudElement$Alignment alignment2, HudElement$Alignment alignment3) {
      double d = this.getScaledWidth();
      double d2 = this.getScaledHeight();
      boolean flag = !(!alignment2.equals(HudElement$Alignment.TOP_LEFT) && !alignment2.equals(HudElement$Alignment.BOTTOM_LEFT));

      boolean flag2 = flag;
      if (!alignment2.equals(HudElement$Alignment.TOP_RIGHT) && !alignment2.equals(HudElement$Alignment.BOTTOM_RIGHT)) {
         flag = false;
      } else {
         flag = true;
      }

      boolean flag3 = flag;
      if (!alignment2.equals(HudElement$Alignment.TOP_LEFT) && !alignment2.equals(HudElement$Alignment.TOP_RIGHT)) {
         flag = false;
      } else {
         flag = true;
      }

      boolean flag4 = flag;
      if (!alignment2.equals(HudElement$Alignment.BOTTOM_LEFT) && !alignment2.equals(HudElement$Alignment.BOTTOM_RIGHT)) {
         flag = false;
      } else {
         flag = true;
      }

      boolean flag5 = flag;
      if (!flag3 || !alignment3.equals(HudElement$Alignment.TOP_LEFT) && !alignment3.equals(HudElement$Alignment.BOTTOM_LEFT)) {
         flag = false;
      } else {
         flag = true;
      }

      boolean flag6 = flag;
      if (!flag2 || !alignment3.equals(HudElement$Alignment.TOP_RIGHT) && !alignment3.equals(HudElement$Alignment.BOTTOM_RIGHT)) {
         flag = false;
      } else {
         flag = true;
      }

      boolean flag7 = flag;
      if (!flag5 || !alignment3.equals(HudElement$Alignment.TOP_LEFT) && !alignment3.equals(HudElement$Alignment.TOP_RIGHT)) {
         flag = false;
      } else {
         flag = true;
      }

      boolean flag8 = flag;
      if (!flag4 || !alignment3.equals(HudElement$Alignment.BOTTOM_LEFT) && !alignment3.equals(HudElement$Alignment.BOTTOM_RIGHT)) {
         flag = false;
      } else {
         flag = true;
      }

      boolean flag9 = flag;
      if (flag6) {
         this.setX(this.getX() - d);
      }

      if (flag7) {
         this.setX(this.getX() + d);
      }

      if (flag8) {
         this.setY(this.getY() - d2);
      }

      if (flag9) {
         this.setY(this.getY() + d2);
      }
   }

   @Override
   public void onDisable() {
      this.listening = false;
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {
      if (this.isDragging() && n == 0) {
         this.dragging = false;
      }
   }

   @Override
   public boolean isHovered(double d, double d2) {
      return RusherHackAPI.getThemeManager().getHudHandler().isElementHovered(this, d, d2);
   }

   public void setDisplayName(String str) {
      this.displayName = str;
   }

   @Override
   public void mouseMoved(double d, double d2) {
      if (this.isDragging()) {
         this.setStartX(d - this.dragOffsetX);
         this.setStartY(d2 - this.dragOffsetY);
      }
   }

   public HudElement(String str, String str2) {
      this(str);
      this.setDescription(str2);
   }

   @Override
   public void setY(double d) {
      Window window = Globals.mc.getWindow();
      double d2 = d / window.getGuiScaledHeight();
      super.setY(d2);
   }

   @Override
   public double getScale() {
      return RusherHackAPI.getHudManager().getScale();
   }

   @Override
   public List<Setting<?>> getSettings() {
      return this.settings;
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      if (this.shouldUpdateAlignment()) {
         HudElement$Alignment alignment2 = calculateAlignment(this);
         if (!this.alignment.equals(alignment2)) {
            this.correctPosition(this.alignment, alignment2);
            this.alignment = alignment2;
         }
      }

      this.renderContent(context, d, d2);
   }

   @Override
   public void toggle() {
      boolean flag = !this.isToggled();

      this.setToggled(flag);
   }
}
