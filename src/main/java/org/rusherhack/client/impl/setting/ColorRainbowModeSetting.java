package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.gui.colorpicker.ColorSettingPanel;

import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.setting.ColorSetting$RainbowMode;
import org.rusherhack.core.setting.EnumSetting;

public final class ColorRainbowModeSetting extends EnumSetting<ColorSetting$RainbowMode> {
   public final ColorSetting colorSetting;

   public void setMode(ColorSetting$RainbowMode rainbowMode) {
      super.setValue(rainbowMode);
      this.colorSetting.setRainbowMode(rainbowMode);
   }

   public ColorRainbowModeSetting(ColorSettingPanel colorSettingPanel, String str, ColorSetting$RainbowMode rainbowMode, ColorSetting colorSetting2) {
      super(str, rainbowMode);
      this.colorSetting = colorSetting2;
   }

   public ColorSetting$RainbowMode getMode() {
      return this.colorSetting.getRainbowMode();
   }

   @Override
   public org.rusherhack.client.api.setting.ColorSetting$RainbowMode getValue() { return this.getMode(); }
   @Override
   public void setValue(org.rusherhack.client.api.setting.ColorSetting$RainbowMode rainbowMode) { this.setMode(rainbowMode); }
}
