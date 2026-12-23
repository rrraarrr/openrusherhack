package org.rusherhack.client.api.setting;

public enum ColorSetting$RainbowMode {
   DEFAULT,
   RAINBOW,
   GRADIENT;

   private static final ColorSetting$RainbowMode[] $VALUES = $values();

   private static ColorSetting$RainbowMode[] $values() {
      ColorSetting$RainbowMode[] rainbowModes = new ColorSetting$RainbowMode[]{DEFAULT, null, null};
      rainbowModes[1] = RAINBOW;
      rainbowModes[2] = GRADIENT;
      return rainbowModes;
   }

   static {
   }
}
