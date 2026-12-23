package org.rusherhack.client.impl.module.misc;
public enum SkinBlinkMode {
   ALL,
   RANDOM;

   private static final SkinBlinkMode[] $VALUES = $values();

   static {
   }

   private static SkinBlinkMode[] $values() {
      SkinBlinkMode[] skinBlinkModes = new SkinBlinkMode[]{ALL, null};
      skinBlinkModes[1] = RANDOM;
      return skinBlinkModes;
   }
}
