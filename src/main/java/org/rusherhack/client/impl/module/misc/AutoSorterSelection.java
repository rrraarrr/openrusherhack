package org.rusherhack.client.impl.module.misc;
public enum AutoSorterSelection {
   PULL,
   PUT,
   OFF;

   private static final AutoSorterSelection[] $VALUES = $values();

   private static AutoSorterSelection[] $values() {
      AutoSorterSelection[] autoSorterSelections = new AutoSorterSelection[]{PULL, null, null};
      autoSorterSelections[1] = PUT;
      autoSorterSelections[2] = OFF;
      return autoSorterSelections;
   }

   static {
   }
}
