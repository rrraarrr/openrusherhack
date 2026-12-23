package org.rusherhack.client.impl.util.enums;

public enum AutoSorterMatchMode {
   COLOR,
   ITEM,
   EXACT;

   private static final AutoSorterMatchMode[] $VALUES = $values();

   static {
   }

   private static AutoSorterMatchMode[] $values() {
      AutoSorterMatchMode[] autoSorterMatchModes = new AutoSorterMatchMode[]{COLOR, null, null};
      autoSorterMatchModes[1] = ITEM;
      autoSorterMatchModes[2] = EXACT;
      return autoSorterMatchModes;
   }
}
