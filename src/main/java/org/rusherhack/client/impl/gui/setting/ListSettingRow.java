package org.rusherhack.client.impl.gui.setting;
import org.rusherhack.client.impl.gui.panel.ClassicPanelItem;

import java.util.List;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.setting.ListSetting;
import org.rusherhack.core.setting.Setting;

public final class ListSettingRow<T> extends SettingRowBase<ListSetting<T>> {
   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (((ListSetting)super.setting).isToggleable() && this.isHeaderHovered(d, d2) && n == 0) {
         ListSetting listSetting = (ListSetting)super.setting;
         boolean flag = !((ListSetting)super.setting).isToggled();

         listSetting.setToggled(flag);
         return true;
      } else {
         return super.mouseClicked(d, d2, n);
      }
   }

   public static Setting getSettingForRow(ListSettingRow listSettingRow) {
      return listSettingRow.setting;
   }

   public ListSettingRow(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem, ListSetting<T> listSetting) {
      super(panelBase, classicPanelItem, listSetting);
   }

   @Override
   public void addSettingItems(List<Setting<?>> list) {
      this.addSubItem(new ListSettingItem(this, super.panel, this));
      super.addSettingItems(list);
   }

   @Override
   public boolean showValueText() {
      return ((ListSetting)super.setting).isToggled();
   }

   public static Setting getListSetting(ListSettingRow listSettingRow) {
      return listSettingRow.setting;
   }
}
