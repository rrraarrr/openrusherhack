package org.rusherhack.client.impl.util.enums;

public enum AutoSorterState {
   IDLING,
   PUTTING,
   PULLING;

   private static final AutoSorterState[] $VALUES = $values();

   private static AutoSorterState[] $values() {
      AutoSorterState[] autoSorterStates = new AutoSorterState[]{IDLING, null, null};
      autoSorterStates[1] = PUTTING;
      autoSorterStates[2] = PULLING;
      return autoSorterStates;
   }

   static {
   }
}
