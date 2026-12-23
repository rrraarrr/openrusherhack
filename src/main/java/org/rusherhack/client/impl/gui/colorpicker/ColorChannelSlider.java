package org.rusherhack.client.impl.gui.colorpicker;
import org.rusherhack.client.impl.util.enums.ColorChannel;

import java.awt.Color;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.MathUtils;

public final class ColorChannelSlider extends ColorPickerControlBase {
   private double width;
   final double xOffset;
   final ColorChannel colorChannel;
   private boolean dragging = false;

   public ColorChannelSlider(ColorPickerPopup colorPickerPopup, double d, ColorPickerPopup colorPickerPopup2, ColorChannel colorChannel2) {
      super(colorPickerPopup, d, colorPickerPopup2);
      this.colorChannel = colorChannel2;
      this.width = super.parentPopup.getWidth() - 2.0;
      if (colorChannel2 != ColorChannel.ALPHA) {
         this.width = (super.parentPopup.getWidth() - 4.0) / 3.0;
      }

      switch (this.colorChannel.ordinal()) {
         case 1:
            boolean flag = false;
            this.xOffset = (int)(this.width + 1.0);
            return;
         case 2:
            this.xOffset = (int)(this.width * 2.0 + 2.0);
            return;
         default:
            this.xOffset = 0.0;
      }
   }

   @Override
   public boolean isHovered(double d, double d2) {
      double d3 = super.parentPopup.getX() + this.xOffset;
      if (d >= d3
         && d <= d3 + this.getWidth()
         && d2 >= super.parentPopup.getY() + super.yOffset
         && d2 <= super.parentPopup.getY() + super.yOffset + this.getHeight()) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public double getHeight() {
      return 6.0;
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      IRenderer2D renderer = this.getRenderer();
      ColorSetting colorSetting = super.parentPopup.colorSetting;
      if (this.dragging && colorSetting.isRainbow()) {
         this.dragging = false;
      }

      if (this.dragging) {
         double d3 = super.parentPopup.getX() + this.xOffset;
         double d4 = MathUtils.clamp(d - d3, 0.0, this.getWidth()) / this.getWidth() * 255.0;
         ColorChannelSlider colorChannelSlider;
         switch (this.colorChannel.ordinal()) {
            case 0:
               colorSetting.setRed((int)d4);
               colorChannelSlider = this;
               break;
            case 1:
               colorSetting.setGreen((int)d4);
               colorChannelSlider = this;
               break;
            case 2:
               colorSetting.setBlue((int)d4);
               colorChannelSlider = this;
               break;
            case 3:
               colorSetting.setAlpha((int)d4);
            default:
               colorChannelSlider = this;
         }

         colorChannelSlider.parentPopup.syncFromSetting();
      }

      int n = Color.BLACK.getRGB();
      int n2 = 0;
      IRenderer2D renderer2;
      switch (this.colorChannel.ordinal()) {
         case 0:
            n2 = Color.RED.getRGB();
            renderer2 = renderer;
            break;
         case 1:
            n2 = Color.GREEN.getRGB();
            renderer2 = renderer;
            break;
         case 2:
            n2 = Color.BLUE.getRGB();
            renderer2 = renderer;
            break;
         case 3:
            n = new Color(1, 1, 1, 0).getRGB();
            n2 = ColorUtils.transparency(colorSetting.getValue(), 255).getRGB();
         default:
            renderer2 = renderer;
      }

      renderer2.scissorBox(this.xOffset, super.yOffset, this.xOffset + this.getWidth(), super.yOffset + this.getHeight());
      int n3;
      if (this.colorChannel.equals(ColorChannel.ALPHA)) {
         for (n3 = 0; n3 < this.getHeight(); ) {
            boolean flag = n3 / 3 % 2 == 0;


            for (int i = 0; i < this.getWidth(); ) {
               int n4 = i / 3 % 2;
               byte b;
               if (flag) {
                  b = 1;
               } else {
                  b = 0;
               }

               int n5 = n4 == b ? Color.LIGHT_GRAY.getRGB() : Color.WHITE.getRGB();
               double d5 = i;
               double d6 = super.yOffset + n3;
               double d7;
               int n6;
               if (flag) {
                  d7 = 4.0;
                  n6 = n5;
               } else {
                  d7 = 3.0;
                  n6 = n5;
               }

               renderer.drawRectangle(d5, d6, 3.0, d7, n6);
               i += 3;
            }

            n3 += 3;
         }
      }

      renderer.popScissorBox();
      renderer.drawGradientRectangle(this.xOffset, super.yOffset, this.xOffset + this.getWidth(), super.yOffset, this.getWidth(), this.getHeight(), n, n2);
      int n7 = 0;
      ColorChannelSlider colorChannelSlider2;
      switch (this.colorChannel) {
         case RED:
            n7 = colorSetting.getRed();
            colorChannelSlider2 = this;
            break;
         case GREEN:
            n7 = colorSetting.getGreen();
            colorChannelSlider2 = this;
            break;
         case BLUE:
            n7 = colorSetting.getBlue();
            colorChannelSlider2 = this;
            break;
         case ALPHA:
            n7 = colorSetting.getAlpha();
         default:
            colorChannelSlider2 = this;
      }

      double d8 = colorChannelSlider2.xOffset + n7 / 255.0F * this.getWidth();
      renderer.drawRectangle(d8 - 0.75, super.yOffset, 1.0, 6.0, -1);
   }

   @Override
   public double getWidth() {
      return this.width;
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {
      this.dragging = false;
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      this.dragging = true;
      super.mouseClicked(d, d2, n);
      return true;
   }
}
