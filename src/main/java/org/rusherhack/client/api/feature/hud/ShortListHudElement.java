package org.rusherhack.client.api.feature.hud;

import java.awt.Color;
import net.minecraft.network.chat.Component;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public abstract class ShortListHudElement extends HudElement {
   private double lastHeight;
   private final ColorSetting colorSetting = new ShortListHudElement$1(this, "Color", new Color(255, 255, 255)).setVisibility(() -> {
      if (!RusherHackAPI.getHudManager().isThemeColorSynced()) {
         return true;
      } else {
         return false;
      }
   }).setAlphaAllowed(false);
   private Component[] components;
   public static final double PADDING = 1.0;
   public final EnumSetting<ShortListHudElement$TextAxis> axis = new EnumSetting<>("Axis", ShortListHudElement$TextAxis.X);
   private double lastWidth;
   public static final Component COMMA_SEPARATOR_COMPONENT = Component.literal(", ");

   @Override
   public void tick() {
      this.components = this.getComponents();
   }

   @Override
   public double getWidth() {
      return !(this.lastWidth <= 0.0) || Globals.mc.player != null && Globals.mc.level != null
         ? this.lastWidth
         : this.getFontRenderer().getStringWidth(this.getDisplayName());
   }

   public abstract Component[] getComponents();

   @Override
   public void renderContent(RenderContext context, double d, double d2) {
      if (this.components != null) {
         this.getRenderer();
         IFontRenderer font = this.getFontRenderer();
         int n = this.colorSetting.getValue().getRGB();
         switch ((ShortListHudElement$TextAxis)this.axis.getValue()) {
            case X:
               double d3 = 1.0;

               int n2;
               for (n2 = 0; n2 < this.components.length; n2++) {
                  Component component;
                  if ((component = this.components[n2]) != null) {
                     if (n2 != 0) {
                        component = COMMA_SEPARATOR_COMPONENT.copy().append(component);
                     }

                     d3 = font.drawString(component, d3, 1.0, n);
                  }
               }

               this.lastWidth = d3 + 1.0;
               this.lastHeight = font.getFontHeight() + 2.0;
               return;
            case Y:
               HudElement$Alignment alignment = this.getAlignment();
               double d4 = 1.0;
               double d5 = 1.0;
               double d6 = 0.0;
               Component[] components2 = this.components;
               int n3 = this.components.length;

               int n4;
               for (n4 = 0; n4 < n3; n4++) {
                  Component component2;
                  if ((component2 = components2[n4]) != null) {
                     double d7 = font.getStringWidth(component2.getString());
                     if (alignment != null) {
                        d4 = switch (ShortListHudElement$2.$SwitchMap$org$rusherhack$client$api$feature$hud$HudElement$Alignment[alignment.ordinal()]) {
                           case 1, 2 -> 1.0;
                           case 3, 4 -> this.getWidth() - d7 - 1.0;
                           case 5 -> this.getWidth() / 2.0 - d7 / 2.0;
                           default -> throw new MatchException(null, null);
                        };
                     }

                     font.drawString(component2, d4, d5, n);
                     d5 += font.getFontHeight() + 1.0;
                     d6 = Math.max(d6, d7);
                  }
               }

               this.lastWidth = d6 + 2.0;
               this.lastHeight = d5;
         }
      }
   }

   @Override
   public double getHeight() {
      return !(this.lastHeight <= 0.0) || Globals.mc.player != null && Globals.mc.level != null ? this.lastHeight : this.getFontRenderer().getFontHeight() + 2.0;
   }

   public ShortListHudElement(String str) {
      super(str);
      Setting[] settings = new Setting[]{this.colorSetting, null};
      settings[1] = this.axis;
      this.registerSettings(settings);
   }
}
