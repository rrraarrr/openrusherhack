package org.rusherhack.client.impl.gui.setting;
import org.rusherhack.client.impl.gui.panel.ClassicPanelItem;
import org.rusherhack.client.impl.gui.panel.SettingPanelItemBase;
import org.rusherhack.client.impl.gui.window.ListEditorWindow;

import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.setting.ListSetting;

public final class ListSettingItem extends SettingPanelItemBase {
   public final ListSettingRow listSettingRow;

   public ListSettingItem(ListSettingRow listSettingRow2, PanelBase panelBase, ClassicPanelItem classicPanelItem) {
      super(panelBase, classicPanelItem);
      this.listSettingRow = listSettingRow2;
   }

   @Override
   public boolean showValueText() {
      return true;
   }

   @Override
   public String getLabelText() {
      return String.format("Edit List (%s)", new Object[]{((ListSetting)ListSettingRow.getListSetting(this.listSettingRow)).getList().size()});
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.isHeaderHovered(d, d2)) {
         RusherHackClient.rusherHackClient.getWindowManager().popupWindow(new ListEditorWindow(this.listSettingRow));
         return true;
      } else {
         return super.mouseClicked(d, d2, n);
      }
   }
}
