package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.module.client.ColorsModule;

import java.awt.Color;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.setting.ColorSetting$RainbowMode;

public final class ColorsPrimarySetting extends ColorSetting {
   public final ColorsModule colorsModule;

   public ColorsPrimarySetting(ColorsModule colorsModule2, String str, Color color) {
      super(str, color);
      this.colorsModule = colorsModule2;
   }

   @Override
   public void setHue(float f) {
      this.colorsModule.primaryColor().setHue(f);
   }

   @Override
   public void setBlue(int n) {
      this.colorsModule.primaryColor().setBlue(n);
   }

   @Override
   public boolean isAlphaAllowed() {
      return this.colorsModule.primaryColor().isAlphaAllowed();
   }

   @Override
   public boolean isRainbow() {
      return this.colorsModule.primaryColor().isRainbow();
   }

   @Override
   public void setAlpha(int n) {
      this.colorsModule.primaryColor().setAlpha(n);
   }

   @Override
   public void setRed(int n) {
      this.colorsModule.primaryColor().setRed(n);
   }

   @Override
   public Color getValue() {
      return this.colorsModule.primaryColor().getValue();
   }

   @Override
   public void setGreen(int n) {
      this.colorsModule.primaryColor().setGreen(n);
   }

   @Override
   public ColorSetting setRainbow(boolean flag) {
      return this.colorsModule.primaryColor().setRainbow(flag);
   }

   @Override
   public boolean isRainbowAllowed() {
      return this.colorsModule.primaryColor().isRainbowAllowed();
   }

   @Override
   public Color getRealValue() {
      return this.colorsModule.primaryColor().getValue();
   }

   @Override
   public int getAlpha() {
      return this.colorsModule.primaryColor().getAlpha();
   }

   public void setPrimaryValue(Color color) {
      this.colorsModule.primaryColor().setValue(color);
   }

   @Override
   public void setRainbowOffset(int n) {
      this.colorsModule.primaryColor().setRainbowOffset(n);
   }

   @Override
   public int getRainbowOffset() {
      return this.colorsModule.primaryColor().getRainbowOffset();
   }

   @Override
   public ColorSetting$RainbowMode getRainbowMode() {
      return this.colorsModule.primaryColor().getRainbowMode();
   }

   @Override
   public boolean reset() {
      return this.colorsModule.primaryColor().reset();
   }

   @Override
   public void setRainbowMode(ColorSetting$RainbowMode rainbowMode) {
      this.colorsModule.primaryColor().setRainbowMode(rainbowMode);
   }

   @Override
   public void setValue(java.awt.Color color) { this.setPrimaryValue(color); }
}
