package org.rusherhack.client.impl.util.enums;

public enum ArmorHudAxis {
   X,
   Y;

   private static final ArmorHudAxis[] $VALUES = $values();

   private static ArmorHudAxis[] $values() {
      ArmorHudAxis[] armorHudAxisArray = new ArmorHudAxis[]{X, null};
      armorHudAxisArray[1] = Y;
      return armorHudAxisArray;
   }

   static {
   }
}
