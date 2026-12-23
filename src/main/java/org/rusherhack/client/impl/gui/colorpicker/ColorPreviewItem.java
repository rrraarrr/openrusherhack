package org.rusherhack.client.impl.gui.colorpicker;
import org.rusherhack.client.impl.gui.panel.ClassicPanelItem;
import org.rusherhack.client.impl.gui.panel.SettingPanelItemBase;

import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.ui.panel.PanelBase;

public final class ColorPreviewItem extends SettingPanelItemBase {
   private final ColorSetting colorSetting;

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.isHeaderHovered(d, d2) && n == 0) {
         ColorSetting colorSetting2 = this.colorSetting;
         boolean flag = !this.colorSetting.isThemeSync();

         colorSetting2.setThemeSync(flag);
         return true;
      } else {
         return super.mouseClicked(d, d2, n);
      }
   }

   public ColorPreviewItem(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem, ColorSetting colorSetting2) {
      super(panelBase, classicPanelItem);
      this.colorSetting = colorSetting2;
   }

   @Override
   public boolean showValueText() {
      return this.colorSetting.isThemeSync();
   }

   @Override
   public String getLabelText() {
      return "ThemeSync";
   }
}
