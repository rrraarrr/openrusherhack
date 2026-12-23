package org.rusherhack.client.impl.gui.colorpicker;

import java.awt.Color;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.utils.MathUtils;

public final class ColorHueSlider extends ColorPickerControlBase {
   boolean dragging = false;
   public float hue = this.parentPopup.colorSetting.getHue();

   @Override
   public void render(RenderContext context, double d, double d2) {
      IRenderer2D renderer = this.getRenderer();
      ColorSetting colorSetting = super.parentPopup.colorSetting;
      if (this.dragging && colorSetting.isRainbow()) {
         this.dragging = false;
      }

      if (this.dragging) {
         double x = super.parentPopup.getX();
         float f = (float)(MathUtils.clamp(d - x, 0.0, this.getWidth() - 1.0) / this.getWidth());
         colorSetting.setHue(this.hue = f);
      }

      int n = Color.getHSBColor(0.0F, 1.0F, 1.0F).getRGB();

      for (int i = 0; i < this.getWidth(); ) {
         int n2 = Color.getHSBColor((float)((i + 1) / this.getWidth()), 1.0F, 1.0F).getRGB();
         double d3 = i;
         double d4 = super.yOffset;
         double d5 = i + 1.0F;
         double height = this.getHeight();
         int n3 = n;
         i++;
         n = n2;
         renderer.drawGradientRectangle(d3, d4, d5, 0.0, 1.1F, height, n3, n2);
      }

      double d6 = this.getHue() * this.getWidth();
      renderer.drawRectangle(d6 - 0.75, super.yOffset, 1.0, 6.0, -1);
   }

   public float getHue() {
      return super.parentPopup.colorSetting.isRainbow() ? super.parentPopup.colorSetting.getHue() : this.hue;
   }

   public ColorHueSlider(ColorPickerPopup colorPickerPopup, double d, ColorPickerPopup colorPickerPopup2) {
      super(colorPickerPopup, d, colorPickerPopup2);
   }

   @Override
   public double getHeight() {
      return 6.0;
   }

   public int getColorAt(double d, double d2) {
      if (!(d < 0.0) && !(d > this.getWidth()) && !(d2 < 0.0) && !(d2 > this.getWidth())) {
         d /= this.getWidth();
         d2 = 1.0 - d2 / this.getWidth();
         return Color.HSBtoRGB(this.hue, (float)d, (float)d2);
      } else {
         return 0;
      }
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      this.dragging = true;
      super.mouseClicked(d, d2, n);
      return true;
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {
      this.dragging = false;
   }
}
