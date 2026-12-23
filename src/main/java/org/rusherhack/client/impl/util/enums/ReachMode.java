package org.rusherhack.client.impl.util.enums;

public enum ReachMode {
   NORMAL,
   INFINITE;

   private static final ReachMode[] $VALUES = $values();

   static {
   }

   private static ReachMode[] $values() {
      ReachMode[] reachModes = new ReachMode[]{NORMAL, null};
      reachModes[1] = INFINITE;
      return reachModes;
   }
}
