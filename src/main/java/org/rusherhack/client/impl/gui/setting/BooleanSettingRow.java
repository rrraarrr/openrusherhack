package org.rusherhack.client.impl.gui.setting;
import org.rusherhack.client.impl.gui.panel.ClassicPanelItem;

import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.setting.BooleanSetting;

public final class BooleanSettingRow extends SettingRowBase<BooleanSetting> {
   @Override
   public boolean showValueText() {
      return (Boolean)((BooleanSetting)super.setting).getValue();
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.isHeaderHovered(d, d2) && n == 0) {
         BooleanSetting setting = (BooleanSetting)super.setting;
         boolean flag = !(Boolean)((BooleanSetting)super.setting).getValue();

         setting.setValue(flag);
         return true;
      } else {
         return super.mouseClicked(d, d2, n);
      }
   }

   public BooleanSettingRow(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem, BooleanSetting setting) {
      super(panelBase, classicPanelItem, setting);
   }
}
