package org.rusherhack.client.impl.gui.list;
import org.rusherhack.client.impl.gui.window.ListEditorWindow;

import java.util.List;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.view.ListView;
import org.rusherhack.client.api.ui.window.view.ListView$Column;
import org.rusherhack.core.setting.ListSetting;

public final class SelectedItemsListView extends ListView<SelectedItemContent> {
   public SelectedItemsListView(ListEditorWindow listEditorWindow, String str, Window window, List list) {
      super(str, window, list);
      ListView$Column column = this.addColumn(((ListSetting)listEditorWindow.listSettingRow.getSetting()).getElementAttributes(null)[0]);
      this.sortByColumn(column);
   }
}
