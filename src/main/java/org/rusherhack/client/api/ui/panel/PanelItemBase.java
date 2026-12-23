package org.rusherhack.client.api.ui.panel;

import java.util.ArrayList;
import java.util.List;

public abstract class PanelItemBase<T extends IPanelItem> implements IPanelItem {
   public final T parent;
   public final List<T> subItems = new ArrayList<>();
   public final PanelBase<?> panel;

   public PanelBase<?> getPanel() {
      return this.panel;
   }

   public PanelItemBase(PanelBase<?> panelBase, T t) {
      this.panel = panelBase;
      this.parent = (T)t;
   }

   public List<T> getSubItemList() {
      return this.subItems;
   }

   public void addSubItem(T t) {
      this.subItems.add((T)t);
   }

   public T getParent() {
      return this.parent;
   }
}
