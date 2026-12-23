package org.rusherhack.client.impl.util.enums;

public enum ColorSyncMode {
   RAINBOW,
   GRADIENT;

   private static final ColorSyncMode[] $VALUES = $values();

   static {
   }

   private static ColorSyncMode[] $values() {
      ColorSyncMode[] colorSyncModes = new ColorSyncMode[]{RAINBOW, null};
      colorSyncModes[1] = GRADIENT;
      return colorSyncModes;
   }
}
