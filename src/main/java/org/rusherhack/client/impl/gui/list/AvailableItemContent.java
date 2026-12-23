package org.rusherhack.client.impl.gui.list;
import org.rusherhack.client.impl.gui.window.ListEditorWindow;

import org.rusherhack.client.api.ui.window.content.ListItemContent;
import org.rusherhack.client.api.ui.window.view.ListView$Column;
import org.rusherhack.core.setting.ListSetting;

public final class AvailableItemContent<T> extends ListItemContent {
   public final ListEditorWindow listEditorWindow;
   private final AvailableItemsListView availableItemsListView;
   private final T value;

   public AvailableItemContent(ListEditorWindow listEditorWindow2, Object obj, AvailableItemsListView availableItemsListView2) {
      super(listEditorWindow2, availableItemsListView2);
      this.listEditorWindow = listEditorWindow2;
      this.value = (T)obj;
      this.availableItemsListView = availableItemsListView2;
   }

   @Override
   public void onDoubleClick() {
      ((ListSetting)this.listEditorWindow.listSettingRow.getSetting()).remove(this.value);
      this.listEditorWindow.dirty = true;
   }

   @Override
   public String getAsString(ListView$Column column) {

      for (int i = 0; i < this.availableItemsListView.strings.length; i++) {
         String str = this.availableItemsListView.strings[i];
         String[] strings;
         if (column.getName().equalsIgnoreCase(str) && (strings = ((ListSetting)this.listEditorWindow.listSettingRow.getSetting()).getElementAttributes(this.value)).length > i) {
            return strings[i];
         }
      }

      return "null";
   }
}
