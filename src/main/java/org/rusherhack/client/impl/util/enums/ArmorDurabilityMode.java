package org.rusherhack.client.impl.util.enums;

public enum ArmorDurabilityMode {
   OFF,
   PERCENTAGE,
   WHOLE;

   private static final ArmorDurabilityMode[] $VALUES = $values();

   static {
   }

   private static ArmorDurabilityMode[] $values() {
      ArmorDurabilityMode[] armorDurabilityModes = new ArmorDurabilityMode[]{OFF, null, null};
      armorDurabilityModes[1] = PERCENTAGE;
      armorDurabilityModes[2] = WHOLE;
      return armorDurabilityModes;
   }
}
