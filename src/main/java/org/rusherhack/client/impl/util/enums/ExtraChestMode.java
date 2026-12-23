package org.rusherhack.client.impl.util.enums;

public enum ExtraChestMode {
   STEAL,
   FILL,
   DROP,
   OFF;

   private static final ExtraChestMode[] $VALUES = $values();

   static {
   }

   private static ExtraChestMode[] $values() {
      ExtraChestMode[] extraChestModes = new ExtraChestMode[]{STEAL, null, null, null};
      extraChestModes[1] = FILL;
      extraChestModes[2] = DROP;
      extraChestModes[3] = OFF;
      return extraChestModes;
   }
}
