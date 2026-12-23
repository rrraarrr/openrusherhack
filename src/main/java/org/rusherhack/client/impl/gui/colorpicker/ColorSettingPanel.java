package org.rusherhack.client.impl.gui.colorpicker;
import org.rusherhack.client.impl.gui.panel.ClassicPanelItem;
import org.rusherhack.client.impl.gui.panel.SettingPanelItemBase;
import org.rusherhack.client.impl.gui.setting.EnumSettingRow;
import org.rusherhack.client.impl.gui.setting.NumberSliderItem;
import org.rusherhack.client.impl.setting.ColorRainbowModeSetting;
import org.rusherhack.client.impl.setting.ColorRainbowOffsetSetting;

import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.setting.ColorSetting$RainbowMode;
import org.rusherhack.client.api.ui.panel.PanelBase;

public final class ColorSettingPanel extends SettingPanelItemBase {
   private final ColorSetting colorSetting;

   @Override
   public boolean isVisible() {
      if (!this.colorSetting.isThemeSync()) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.isHeaderHovered(d, d2) && n == 0) {
         ColorSetting colorSetting2 = this.colorSetting;
         boolean flag = !this.colorSetting.isRainbow();

         colorSetting2.setRainbow(flag);
         return true;
      } else {
         return super.mouseClicked(d, d2, n);
      }
   }

   @Override
   public String getLabelText() {
      return "Rainbow";
   }

   @Override
   public boolean showValueText() {
      return this.colorSetting.isRainbow();
   }

   public ColorSettingPanel(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem, ColorSetting colorSetting2) {
      super(panelBase, classicPanelItem);
      this.colorSetting = colorSetting2;
      ColorRainbowModeSetting colorRainbowModeSetting = new ColorRainbowModeSetting(this, "Override", ColorSetting$RainbowMode.DEFAULT, colorSetting2);
      ColorRainbowOffsetSetting colorRainbowOffsetSetting = new ColorRainbowOffsetSetting(this, "Offset", 0, 0, 1000, colorSetting2);
      this.addSubItem(new EnumSettingRow(panelBase, this, colorRainbowModeSetting));
      this.addSubItem(new NumberSliderItem(panelBase, this, colorRainbowOffsetSetting));
   }
}
