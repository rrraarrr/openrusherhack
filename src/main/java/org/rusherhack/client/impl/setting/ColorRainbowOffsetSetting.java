package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.gui.colorpicker.ColorSettingPanel;

import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.setting.NumberSetting;

public final class ColorRainbowOffsetSetting extends NumberSetting<Integer> {
   public final ColorSetting colorSetting;

   public void setOffset(Integer n) {
      super.setValue(n);
      this.colorSetting.setRainbowOffset(n);
   }

   public ColorRainbowOffsetSetting(ColorSettingPanel colorSettingPanel, String str, Integer n, Integer n2, Integer n3, ColorSetting colorSetting2) {
      super(str, n, n2, n3);
      this.colorSetting = colorSetting2;
   }

   public Integer getOffset() {
      return this.colorSetting.getRainbowOffset();
   }

   @Override
   public java.lang.Integer getValue() { return this.getOffset(); }
   @Override
   public void setValue(java.lang.Integer n) { this.setOffset(n); }
}
