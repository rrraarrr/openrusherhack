package org.rusherhack.client.impl.gui.list;
import org.rusherhack.client.impl.gui.window.ListEditorWindow;

import org.rusherhack.client.api.ui.window.content.ListItemContent;
import org.rusherhack.client.api.ui.window.view.ListView;
import org.rusherhack.client.api.ui.window.view.ListView$Column;
import org.rusherhack.core.setting.ListSetting;

public final class SelectedItemContent<T> extends ListItemContent {
   public final ListEditorWindow listEditorWindow;
   private final T value;

   @Override
   public String getAsString(ListView$Column column) {
      return ((ListSetting)this.listEditorWindow.listSettingRow.getSetting()).getElementDisplayName(this.value);
   }

   public SelectedItemContent(ListEditorWindow listEditorWindow2, Object obj, ListView listView) {
      super(listEditorWindow2, listView);
      this.listEditorWindow = listEditorWindow2;
      this.value = (T)obj;
   }

   @Override
   public void onDoubleClick() {
      ((ListSetting)this.listEditorWindow.listSettingRow.getSetting()).add(this.value);
      this.listEditorWindow.dirty = true;
   }
}
