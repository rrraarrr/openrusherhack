package org.rusherhack.client.impl.util.enums;

public enum LegacyDisplayMode {
   OFF,
   TEXT,
   BACKGROUND;

   private static final LegacyDisplayMode[] $VALUES = $values();

   private static LegacyDisplayMode[] $values() {
      LegacyDisplayMode[] legacyDisplayModes = new LegacyDisplayMode[]{OFF, null, null};
      legacyDisplayModes[1] = TEXT;
      legacyDisplayModes[2] = BACKGROUND;
      return legacyDisplayModes;
   }

   static {
   }
}
