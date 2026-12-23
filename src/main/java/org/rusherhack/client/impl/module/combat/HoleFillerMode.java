package org.rusherhack.client.impl.module.combat;
public enum HoleFillerMode {
   ACTIVE,
   MACRO;

   private static final HoleFillerMode[] $VALUES = $values();

   private static HoleFillerMode[] $values() {
      HoleFillerMode[] holeFillerModes = new HoleFillerMode[]{ACTIVE, null};
      holeFillerModes[1] = MACRO;
      return holeFillerModes;
   }

   static {
   }
}
