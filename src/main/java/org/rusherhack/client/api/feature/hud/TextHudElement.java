package org.rusherhack.client.api.feature.hud;

import java.awt.Color;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public abstract class TextHudElement extends HudElement {
   private final ColorSetting colorSetting;
   private final BooleanSetting colon;
   private final BooleanSetting label;
   private final ColorSetting colorSetting2;
   public static final double PADDING = 1.0;
   private double lastWidth = 0.0;
   private final boolean showLabel;

   @Override
   public double getHeight() {
      return this.getFontRenderer().getFontHeight() + 2.0;
   }

   public TextHudElement(String str, boolean flag) {
      super(str);
      this.colorSetting = new TextHudElement$1(this, "Color", new Color(255, 255, 255)).setVisibility(() -> {
         if (!RusherHackAPI.getHudManager().isThemeColorSynced()) {
            return true;
         } else {
            return false;
         }
      }).setAlphaAllowed(false);
      this.label = new BooleanSetting("Label", true);
      this.colorSetting2 = new TextHudElement$2(this, "Color", new Color(0, 100, 255)).setVisibility(() -> {
         if (!RusherHackAPI.getHudManager().isThemeColorSynced()) {
            return true;
         } else {
            return false;
         }
      }).setAlphaAllowed(false);
      this.colon = new BooleanSetting("Colon", true);
      this.showLabel = flag;
      this.registerSettings(new Setting[]{this.colorSetting});
      if (this.showLabel) {
         BooleanSetting setting = this.label;
         Setting[] settings = new Setting[]{this.colorSetting2, null};
         settings[1] = this.colon;
         setting.addSubSettings(settings);
         this.registerSettings(new Setting[]{this.label});
      }
   }

   public abstract String getText();

   public String getLabel() {
      return this.getName();
   }

   public TextHudElement(String str) {
      this(str, true);

   }

   @Override
   public boolean shouldUpdateAlignment() {
      return true;
   }

   @Override
   public void renderContent(RenderContext context, double d, double d2) {
      double d3 = 1.0;
      if (this.showLabel && (Boolean)this.label.getValue()) {
         d3 = this.getFontRenderer().drawString(this.getLabel() + (this.colon.getValue() ? ": " : " "), d3, 1.0, this.colorSetting2.getValueRGB());
      }

      String text = this.getText();
      IFontRenderer font = this.getFontRenderer();
      String str;
      double d4;
      if (text != null) {
         str = text;
         d4 = d3;
      } else {
         str = "null";
         d4 = d3;
      }

      this.lastWidth = font.drawString(str, d4, 1.0, this.colorSetting.getValueRGB()) + 1.0;
   }

   @Override
   public double getWidth() {
      return Globals.mc.player != null && Globals.mc.level != null ? this.lastWidth : this.getFontRenderer().getStringWidth(this.getDisplayName());
   }
}
