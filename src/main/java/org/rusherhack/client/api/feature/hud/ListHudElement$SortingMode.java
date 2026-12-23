package org.rusherhack.client.api.feature.hud;

import java.util.Comparator;

public enum ListHudElement$SortingMode {
   LEXICOGRAPHICAL(Comparator.comparingDouble(a -> -a.getWidth())),
   ALPHABETICAL(Comparator.comparing(ListHudElement$ListItem::toString));

   public final Comparator<ListHudElement$ListItem> comparator;
   private static final ListHudElement$SortingMode[] $VALUES = $values();

   ListHudElement$SortingMode(Comparator<ListHudElement$ListItem> comparator2) {
      this.comparator = comparator2;
   }

   private static ListHudElement$SortingMode[] $values() {
      ListHudElement$SortingMode[] sortingModes = new ListHudElement$SortingMode[]{LEXICOGRAPHICAL, null};
      sortingModes[1] = ALPHABETICAL;
      return sortingModes;
   }

   static {
   }
}
