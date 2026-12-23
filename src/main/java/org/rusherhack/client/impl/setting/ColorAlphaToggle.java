package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.gui.colorpicker.ColorPickerControlBase;
import org.rusherhack.client.impl.gui.colorpicker.ColorPickerPopup;

import java.awt.Color;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.MathUtils;

public final class ColorAlphaToggle extends ColorPickerControlBase {
   public double cursorY;
   public final float size;
   public double cursorX;
   public boolean dragging = false;

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      this.dragging = true;
      super.mouseClicked(d, d2, n);
      return true;
   }

   @Override
   public double getHeight() {
      return this.size;
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {
      this.dragging = false;
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      IRenderer2D renderer = this.getRenderer();
      ColorSetting colorSetting = this.parentPopup.colorSetting;
      float f = this.parentPopup.colorHueSlider.hue;
      if (this.dragging && colorSetting.isRainbow()) {
         this.dragging = false;
      }

      if (this.dragging) {
         double x = this.parentPopup.getX();
         double d3 = this.parentPopup.getY() + this.yOffset;
         double d4 = MathUtils.clamp(d - x, 0.0, this.size);
         double d5 = MathUtils.clamp(d2 - d3, 0.0, this.size);
         this.cursorX = d4;
         this.cursorY = d5;
         colorSetting.setValue(ColorUtils.transparency(new Color(this.parentPopup.colorHueSlider.getColorAt(d4, d5)), colorSetting.getAlpha()));
      }

      renderer.drawRectangle(0.0, this.yOffset, this.size, this.size, Color.HSBtoRGB(f, 1.0F, 1.0F));
      renderer.drawGradientRectangle(
         0.0, this.yOffset, this.size, 0.0, this.size, this.size, Color.WHITE.getRGB(), ColorUtils.transparency(Color.WHITE.getRGB(), 0)
      );
      renderer.drawGradientRectangle(
         0.0, this.yOffset, 0.0, this.yOffset + this.size, this.size, this.size, ColorUtils.transparency(Color.WHITE.getRGB(), 0), Color.BLACK.getRGB()
      );
      double[] doubles;
      double d6 = (doubles = this.getCursorPos())[0];
      renderer.drawCircleOutline(d6, this.yOffset + doubles[1], 1.5, 0.5F, -1);
   }

   public double[] getCursorPos() {
      ColorSetting colorSetting = this.parentPopup.colorSetting;
      if (this.parentPopup.colorSetting.isRainbow()) {
         float[] floats = Color.RGBtoHSB(colorSetting.getRed(), colorSetting.getGreen(), colorSetting.getBlue(), (float[])null);
         double[] doubles = new double[2];
         doubles[0] = this.size * floats[1];
         doubles[1] = this.size * (1.0F - floats[2]);
         return doubles;
      } else {
         double[] doubles2 = new double[]{this.cursorX, 0.0};
         doubles2[1] = this.cursorY;
         return doubles2;
      }
   }

   public ColorAlphaToggle(ColorPickerPopup colorPickerPopup, int n, ColorPickerPopup colorPickerPopup2) {
      super(colorPickerPopup, n, colorPickerPopup2);
      this.cursorY = 0.0;
      this.size = (float)(super.parentPopup.getWidth() - 2.0);
   }
}
