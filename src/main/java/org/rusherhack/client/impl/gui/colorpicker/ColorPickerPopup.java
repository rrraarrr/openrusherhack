package org.rusherhack.client.impl.gui.colorpicker;
import org.rusherhack.client.impl.gui.panel.ClassicPanelItem;
import org.rusherhack.client.impl.gui.setting.ColorSettingRow;
import org.rusherhack.client.impl.setting.ColorAlphaToggle;
import org.rusherhack.client.impl.util.enums.ColorChannel;

import java.awt.Color;
import java.io.IOException;
import java.util.function.Function;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.graphic.IGraphic;
import org.rusherhack.client.api.render.graphic.VectorGraphic;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.utils.ColorUtils;

public final class ColorPickerPopup extends ClassicPanelItem {
   private static Color color;
   private final ColorGradientBox copyButton;
   private final ColorChannelSlider greenSlider;
   public final ColorSetting colorSetting;
   private static final IGraphic graphic;
   private final ColorChannelTextField redTextField;
   static final IGraphic graphic2;
   private final ColorAlphaToggle colorAlphaToggle;
   public final ColorHueSlider colorHueSlider;
   private final ColorGradientBox pasteButton;
   private final ColorChannelTextField hexTextField;
   private final ColorChannelSlider alphaSlider;
   private final ColorChannelTextField greenTextField;
   private Color color2 = null;
   private final ColorChannelSlider blueSlider;
   private final ColorChannelTextField blueTextField;
   private final ColorChannelSlider redSlider;
   private static final IGraphic graphic3;

   static {
      long[] longs = new long[]{2896231236651450400L, -7065103343722430432L};
      Object obj = null;

      VectorGraphic vectorGraphic;
      label33: {
         VectorGraphic vectorGraphic2;
         try {
            vectorGraphic2 = new VectorGraphic("rusherhack/graphics/icon/copy.svg", (int)longs[0], (int)longs[1]);
         } catch (Exception e) {
            RusherHackClient.logger.warn("Failed to load Classic theme copy icon");
            vectorGraphic = (VectorGraphic)obj;
            break label33;
         }

         vectorGraphic = vectorGraphic2;
      }

      graphic = vectorGraphic;
      Object obj2 = null;

      label28: {
         VectorGraphic vectorGraphic3;
         try {
            vectorGraphic3 = new VectorGraphic("rusherhack/graphics/icon/paste.svg", (int)longs[1], (int)longs[1]);
         } catch (Exception e2) {
            RusherHackClient.logger.warn("Failed to load Classic theme paste icon");
            vectorGraphic = (VectorGraphic)obj2;
            break label28;
         }

         vectorGraphic = vectorGraphic3;
      }

      graphic3 = vectorGraphic;
      Object obj3 = null;

      label23: {
         VectorGraphic vectorGraphic4;
         try {
            vectorGraphic4 = new VectorGraphic("rusherhack/graphics/icon/success.svg", (int)longs[1], (int)longs[1]);
         } catch (Exception e3) {
            RusherHackClient.logger.warn("Failed to load Classic theme success icon");
            vectorGraphic = (VectorGraphic)obj3;
            break label23;
         }

         vectorGraphic = vectorGraphic4;
      }

      graphic2 = vectorGraphic;
      color = null;
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.colorAlphaToggle.isHovered(d, d2)) {
         return this.colorAlphaToggle.mouseClicked(d, d2, n);
      }

      if (this.colorHueSlider.isHovered(d, d2)) {
         return this.colorHueSlider.mouseClicked(d, d2, n);
      }

      if (this.redSlider.isHovered(d, d2)) {
         return this.redSlider.mouseClicked(d, d2, n);
      }

      if (this.greenSlider.isHovered(d, d2)) {
         return this.greenSlider.mouseClicked(d, d2, n);
      }

      if (this.blueSlider.isHovered(d, d2)) {
         return this.blueSlider.mouseClicked(d, d2, n);
      }

      if (this.alphaSlider != null && this.alphaSlider.isHovered(d, d2)) {
         return this.alphaSlider.mouseClicked(d, d2, n);
      }

      if (this.copyButton.isHovered(d, d2)) {
         return this.copyButton.mouseClicked(d, d2, n);
      }

      if (this.pasteButton.isHovered(d, d2)) {
         return this.pasteButton.mouseClicked(d, d2, n);
      }

      this.redTextField.mouseClicked(d, d2, n);
      this.greenTextField.mouseClicked(d, d2, n);
      this.blueTextField.mouseClicked(d, d2, n);
      this.hexTextField.mouseClicked(d, d2, n);
      return super.mouseClicked(d, d2, n);
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      if (this.redTextField.keyTyped(n, n2, n3)) {
         return true;
      } else if (this.greenTextField.keyTyped(n, n2, n3)) {
         return true;
      } else if (this.blueTextField.keyTyped(n, n2, n3)) {
         return true;
      } else if (this.hexTextField.keyTyped(n, n2, n3)) {
         return true;
      } else {
         return super.keyTyped(n, n2, n3);
      }
   }

   @Override
   public double getHeight(boolean flag) {
      return super.getHeight(flag) + this.hexTextField.yOffset + 1.0;
   }

   void syncFromSetting() {
      if (this.color2 == null || !this.colorSetting.getRealValue().equals(this.color2)) {
         this.color2 = this.colorSetting.getValue();
         if (!this.colorAlphaToggle.dragging && !this.colorHueSlider.dragging) {
            this.colorHueSlider.hue = this.colorSetting.getHue();
            float[] floats = Color.RGBtoHSB(this.colorSetting.getRed(), this.colorSetting.getGreen(), this.colorSetting.getBlue(), (float[])null);
            this.colorAlphaToggle.cursorX = this.colorAlphaToggle.size * floats[1];
            this.colorAlphaToggle.cursorY = this.colorAlphaToggle.size * (1.0F - floats[2]);
         }
      }
   }

   public ColorPickerPopup(PanelBase<?> panelBase, ColorSettingRow colorSettingRow, ColorSetting colorSetting2) {
      super(panelBase, colorSettingRow);
      this.colorSetting = colorSetting2;
      this.colorAlphaToggle = new ColorAlphaToggle(this, 1, this);
      this.colorHueSlider = new ColorHueSlider(this, this.colorAlphaToggle.getBottomY() + 2.0, this);
      this.redSlider = new ColorChannelSlider(this, this.colorHueSlider.getBottomY() + 2.0, this, ColorChannel.RED);
      this.greenSlider = new ColorChannelSlider(this, this.colorHueSlider.getBottomY() + 2.0, this, ColorChannel.GREEN);
      this.blueSlider = new ColorChannelSlider(this, this.colorHueSlider.getBottomY() + 2.0, this, ColorChannel.BLUE);
      this.redTextField = new ColorChannelTextField(this, this.redSlider.getBottomY() + 1.0, this, this.redSlider);
      this.greenTextField = new ColorChannelTextField(this, this.redSlider.getBottomY() + 1.0, this, this.greenSlider);
      this.blueTextField = new ColorChannelTextField(this, this.redSlider.getBottomY() + 1.0, this, this.blueSlider);
      ColorPickerPopup colorPickerPopup;
      if (this.colorSetting.isAlphaAllowed()) {
         colorPickerPopup = this;
         this.alphaSlider = new ColorChannelSlider(this, this.redTextField.getBottomY() + 2.0, this, ColorChannel.ALPHA);
      } else {
         colorPickerPopup = this;
         this.alphaSlider = null;
      }

      this.hexTextField = new ColorChannelTextField(this, (this.alphaSlider != null ? this.alphaSlider.getBottomY() : this.redTextField.getBottomY()) + 2.0, this, this.colorAlphaToggle.getWidth() - 26.0);
      this.copyButton = new ColorGradientBox(this, "Copy", this.colorAlphaToggle.getWidth() - 25.0, this.hexTextField.yOffset, this, this.hexTextField, (Function<ColorChannelTextField, Boolean>)a -> {
         Globals.mc.keyboardHandler.setClipboard(a.getText());
         color = this.colorSetting.getRealValue();
         return true;
      }, graphic);
      this.pasteButton = new ColorGradientBox(this, "Paste", this.colorAlphaToggle.getWidth() - 12.0, this.hexTextField.yOffset, this, this.hexTextField, (Function<ColorChannelTextField, Boolean>)a2 -> {
         String str = Globals.mc.keyboardHandler.getClipboard();
         Color color3 = color;
         Color color4;
         if (str != null && !str.isBlank() && (color4 = ColorUtils.parseColor(str)) != null) {
            color3 = color4;
         }

         if (color3 != null) {
            this.colorSetting.setValue(color3);
            return true;
         } else {
            return false;
         }
      }, graphic3);
   }

   @Override
   public boolean charTyped(char ch) {
      if (this.redTextField.charTyped(ch)) {
         return true;
      } else if (this.greenTextField.charTyped(ch)) {
         return true;
      } else if (this.blueTextField.charTyped(ch)) {
         return true;
      } else if (this.hexTextField.charTyped(ch)) {
         return true;
      } else {
         return super.charTyped(ch);
      }
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {
      this.colorAlphaToggle.mouseReleased(d, d2, n);
      this.colorHueSlider.mouseReleased(d, d2, n);
      this.redSlider.mouseReleased(d, d2, n);
      this.greenSlider.mouseReleased(d, d2, n);
      this.blueSlider.mouseReleased(d, d2, n);
      if (this.alphaSlider != null) {
         this.alphaSlider.mouseReleased(d, d2, n);
      }

      this.redTextField.mouseReleased(d, d2, n);
      this.greenTextField.mouseReleased(d, d2, n);
      this.blueTextField.mouseReleased(d, d2, n);
      this.hexTextField.mouseReleased(d, d2, n);
      this.copyButton.mouseReleased(d, d2, n);
      this.pasteButton.mouseReleased(d, d2, n);
      super.mouseReleased(d, d2, n);
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      this.syncFromSetting();
      this.colorAlphaToggle.render(context, d, d2);
      this.colorHueSlider.render(context, d, d2);
      this.redSlider.render(context, d, d2);
      this.greenSlider.render(context, d, d2);
      this.blueSlider.render(context, d, d2);
      this.redTextField.render(context, d, d2);
      this.greenTextField.render(context, d, d2);
      this.blueTextField.render(context, d, d2);
      if (this.alphaSlider != null) {
         this.alphaSlider.render(context, d, d2);
      }

      this.hexTextField.render(context, d, d2);
      this.copyButton.render(context, d, d2);
      this.pasteButton.render(context, d, d2);
   }
}
