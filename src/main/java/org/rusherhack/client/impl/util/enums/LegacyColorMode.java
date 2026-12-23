package org.rusherhack.client.impl.util.enums;

public enum LegacyColorMode {
   DYNAMIC,
   STATIC;

   private static final LegacyColorMode[] $VALUES = $values();

   static {
   }

   private static LegacyColorMode[] $values() {
      LegacyColorMode[] legacyColorModes = new LegacyColorMode[]{DYNAMIC, null};
      legacyColorModes[1] = STATIC;
      return legacyColorModes;
   }
}
