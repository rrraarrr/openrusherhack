package org.rusherhack.client.impl.gui.colorpicker;
import org.rusherhack.client.impl.gui.panel.ClassicTheme;

import java.awt.Color;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.setting.ColorSetting;

public final class ColorChannelTextField extends ColorPickerControlBase {
   private final ColorChannelSlider colorChannelSlider;
   private boolean editing = false;
   private String inputBuffer = "";
   private final double width;

   @Override
   public boolean isHovered(double d, double d2) {
      double d3 = super.parentPopup.getX() + (this.colorChannelSlider != null ? this.colorChannelSlider.xOffset : 0.0);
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
   public boolean keyTyped(int n, int n2, int n3) {
      if (this.editing) {
         switch (n) {
            case 256:
            case 257:
               this.editing = false;
               return true;
            case 258:
            default:
               return true;
            case 259:
               if (!this.inputBuffer.isEmpty()) {
                  String str = this.inputBuffer;
                  int n4 = this.inputBuffer.length();
                  this.inputBuffer = str.substring(0, n4 - 1);
               }

               return true;
         }
      } else {
         return super.keyTyped(n, n2, n3);
      }
   }

   public String getText() {
      ColorSetting colorSetting = this.parentPopup.colorSetting;
      if (this.colorChannelSlider == null) {
         return Integer.toHexString(colorSetting.getValueRGB());
      }

      switch (this.colorChannelSlider.colorChannel.ordinal()) {
         case 0:
            return Integer.toString(colorSetting.getRed());
         case 1:
            return Integer.toString(colorSetting.getGreen());
         case 2:
            return Integer.toString(colorSetting.getBlue());
         case 3:
            return Integer.toString(colorSetting.getAlpha());
         default:
            throw new MatchException(null, null);
      }
   }

   @Override
   public double getHeight() {
      return 12.0;
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      IRenderer2D renderer = this.getRenderer();
      double d3 = 0.0;
      if (this.colorChannelSlider != null) {
         d3 = this.colorChannelSlider.xOffset;
      }

      renderer.drawRectangle(d3, super.yOffset, this.getWidth(), this.getHeight(), 1.0F, Color.BLACK.getRGB(), ClassicTheme.INSTANCE.getPrimaryColor().getRGB());
      IFontRenderer font = this.getFontRenderer();
      String str;
      double d4;
      if (this.editing) {
         str = this.inputBuffer;
         d4 = d3;
      } else {
         str = this.getText();
         d4 = d3;
      }

      font.drawString(str, d4 + 2.0, super.yOffset + 2.0, Color.WHITE.getRGB());
   }

   public ColorChannelTextField(ColorPickerPopup colorPickerPopup, double d, ColorPickerPopup colorPickerPopup2, double d2) {
      super(colorPickerPopup, d, colorPickerPopup2);
      this.colorChannelSlider = null;
      this.width = d2;
   }

   public ColorChannelTextField(ColorPickerPopup colorPickerPopup, double d, ColorPickerPopup colorPickerPopup2, ColorChannelSlider colorChannelSlider2) {
      super(colorPickerPopup, d, colorPickerPopup2);
      this.colorChannelSlider = colorChannelSlider2;
      this.width = colorChannelSlider2.getWidth();
   }

   private void applyInput() {
      if (!this.inputBuffer.isEmpty()) {
         try {
            if (this.colorChannelSlider != null) {
               int n = Integer.parseInt(this.inputBuffer);
               ColorChannelTextField colorChannelTextField;
               switch (this.colorChannelSlider.colorChannel.ordinal()) {
                  case 0:
                     colorChannelTextField = this;
                     this.parentPopup.colorSetting.setRed(n);
                     break;
                  case 1:
                     colorChannelTextField = this;
                     this.parentPopup.colorSetting.setGreen(n);
                     break;
                  case 2:
                     colorChannelTextField = this;
                     this.parentPopup.colorSetting.setBlue(n);
                     break;
                  case 3:
                     this.parentPopup.colorSetting.setAlpha(n);
                  default:
                     colorChannelTextField = this;
               }

               colorChannelTextField.parentPopup.syncFromSetting();
               return;
            }

            int n2 = (int)Long.parseLong(this.inputBuffer, 16);
            ColorSetting colorSetting = this.parentPopup.colorSetting;
            colorSetting.setValue(new Color(n2, this.inputBuffer.length() == 8));
            this.parentPopup.syncFromSetting();
            return;
         } catch (Throwable e) {
         }
      }
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.isHovered(d, d2)) {
         if (n == 0) {
            ColorSetting colorSetting = this.parentPopup.colorSetting;
            String str = "";
            ColorChannelTextField colorChannelTextField;
            if (this.colorChannelSlider == null) {
               str = Integer.toHexString(colorSetting.getValueRGB());
               colorChannelTextField = this;
            } else {
               switch (this.colorChannelSlider.colorChannel.ordinal()) {
                  case 0:
                     str = Integer.toString(colorSetting.getRed());
                     colorChannelTextField = this;
                     break;
                  case 1:
                     str = Integer.toString(colorSetting.getGreen());
                     colorChannelTextField = this;
                     break;
                  case 2:
                     str = Integer.toString(colorSetting.getBlue());
                     colorChannelTextField = this;
                     break;
                  case 3:
                     str = Integer.toString(colorSetting.getAlpha());
                  default:
                     colorChannelTextField = this;
               }
            }

            colorChannelTextField.inputBuffer = str;
            this.editing = true;
            return true;
         } else {
            if (this.editing) {
               this.editing = false;
               this.applyInput();
            }

            super.mouseClicked(d, d2, n);
            return true;
         }
      } else {
         if (this.editing) {
            this.editing = false;
            this.applyInput();
         }

         return false;
      }
   }

   private int getChannelValue() {
      if (this.colorChannelSlider != null) {
         switch (this.colorChannelSlider.colorChannel) {
            case RED:
               return super.parentPopup.colorSetting.getRed();
            case GREEN:
               return super.parentPopup.colorSetting.getGreen();
            case BLUE:
               return super.parentPopup.colorSetting.getBlue();
            case ALPHA:
               return super.parentPopup.colorSetting.getAlpha();
         }
      }

      return super.parentPopup.colorSetting.getValueRGB();
   }

   @Override
   public double getWidth() {
      return this.width;
   }

   @Override
   public boolean charTyped(char ch) {
      if (this.editing) {
         boolean flag = this.colorChannelSlider != null;

         if (flag) {
            if (!Character.isDigit(ch)) {
               return false;
            }

            if (Integer.parseInt(this.inputBuffer + ch) > 255) {
               return false;
            }
         } else {
            if (!Character.isDigit(ch = Character.toLowerCase(ch)) && (ch < 'a' || ch > 'f')) {
               return false;
            }

            if (this.inputBuffer.length() == 8) {
               return false;
            }
         }

         this.inputBuffer = this.inputBuffer + ch;
         this.applyInput();
         return true;
      } else {
         return false;
      }
   }
}
