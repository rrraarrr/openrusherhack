package org.rusherhack.client.impl.util.enums;

public enum ExtraTabPingMode {
   NORMAL,
   NUMBER,
   OFF;

   private static final ExtraTabPingMode[] $VALUES = $values();

   static {
   }

   private static ExtraTabPingMode[] $values() {
      ExtraTabPingMode[] extraTabPingModes = new ExtraTabPingMode[]{NORMAL, null, null};
      extraTabPingModes[1] = NUMBER;
      extraTabPingModes[2] = OFF;
      return extraTabPingModes;
   }
}
