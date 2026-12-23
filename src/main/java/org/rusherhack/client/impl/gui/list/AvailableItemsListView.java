package org.rusherhack.client.impl.gui.list;
import org.rusherhack.client.impl.gui.window.ListEditorWindow;

import java.util.List;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.view.ListView;
import org.rusherhack.core.setting.ListSetting;

public final class AvailableItemsListView extends ListView<AvailableItemContent> {
   public final String[] strings;

   public AvailableItemsListView(ListEditorWindow listEditorWindow, String str, Window window, List list) {
      super(str, window, list);
      ListSetting listSetting = (ListSetting)listEditorWindow.listSettingRow.getSetting();
      this.strings = listSetting.getElementAttributes(null);
      String[] strings2 = this.strings;
      int n = this.strings.length;

      for (int i = 0; i < n; ) {
         String str2 = strings2[i];
         i++;
         this.addColumn(str2);
      }

      this.sortByColumn(super.columns.get(0));
      this.setDeleteCallback(AvailableItemContent::onDoubleClick);
   }
}
