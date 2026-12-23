package org.rusherhack.client.impl.util.enums;

public enum AntiLevitationMode {
   REMOVE,
   FLY;

   private static final AntiLevitationMode[] $VALUES = $values();

   static {
   }

   private static AntiLevitationMode[] $values() {
      AntiLevitationMode[] antiLevitationModes = new AntiLevitationMode[]{REMOVE, null};
      antiLevitationModes[1] = FLY;
      return antiLevitationModes;
   }
}
