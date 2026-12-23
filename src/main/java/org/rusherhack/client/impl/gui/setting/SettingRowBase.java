package org.rusherhack.client.impl.gui.setting;
import org.rusherhack.client.impl.gui.panel.ClassicPanelItem;
import org.rusherhack.client.impl.gui.panel.FeaturePanelItemBase;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.setting.Setting;

public class SettingRowBase<T extends Setting<?>> extends FeaturePanelItemBase {
   private double scrollOffset;
   private long lastScrollTime;
   private int hoverTicks = 0;
   public final T setting;
   private boolean y;

   public T getSetting() {
      return this.setting;
   }

   @Override
   public void renderLabel(double d, double d2) {
      IFontRenderer font = this.getPanel().getFontRenderer();
      double d3;
      String str;
      IFontRenderer font2;
      if (!(str = this.getValueText()).isBlank()) {
         double d4 = 2.0 + font.getStringWidth(this.getLabelText());
         double d5 = this.getWidth() - font.getStringWidth(str) - 2.0;
         if (d4 > d5 - 2.0) {
            double d6;
            d5 = (d6 = d5 + (d4 - d5)) + 2.0;
         }

         d3 = d5 + font.getStringWidth(str);
         font2 = font;
         font.drawString(str, d5 - this.scrollOffset, 2.0, Color.LIGHT_GRAY.getRGB());
      } else {
         d3 = 2.0 + font.getStringWidth(this.getLabelText());
         font2 = font;
      }

      font2.drawString(this.getLabelText(), 2.0 - this.scrollOffset, 2.0, -1);
      if (d3 > this.getWidth() && this.isHovered(d, d2)) {
         this.hoverTicks++;
         if (this.hoverTicks > Minecraft.getInstance().getFps() / 1.5) {
            if (this.y) {
               if (d3 - this.scrollOffset >= d3 && System.currentTimeMillis() - this.lastScrollTime > 1000L) {
                  this.y = false;
               }

               if (System.currentTimeMillis() - this.lastScrollTime > 28L && d3 - this.scrollOffset < d3) {
                  this.lastScrollTime = System.currentTimeMillis();
                  this.scrollOffset--;
                  return;
               }
            } else {
               if (d3 + 4.0 - this.scrollOffset <= this.getWidth() && System.currentTimeMillis() - this.lastScrollTime > 1000L) {
                  this.y = true;
               }

               if (System.currentTimeMillis() - this.lastScrollTime > 28L && d3 - this.scrollOffset + 4.0 > this.getWidth()) {
                  this.lastScrollTime = System.currentTimeMillis();
                  this.scrollOffset++;
                  return;
               }
            }
         }
      } else {
         this.hoverTicks = 0;
         this.scrollOffset = 0.0;
         this.y = false;
      }
   }

   public String getValueText() {
      return "";
   }

   public SettingRowBase(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem, T t) {
      super(panelBase, classicPanelItem, t);
      this.scrollOffset = 0.0;
      this.lastScrollTime = System.currentTimeMillis();
      this.setting = (T)t;
      this.addSettingItems(t.getSubSettings());
   }

   @Override
   public boolean showValueText() {
      return true;
   }

   @Override
   public String getLabelText() {
      return this.setting.getDisplayName();
   }
}
