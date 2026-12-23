package org.rusherhack.client.impl.util.enums;

public enum AutoCrystalActionPriority {
   EXPLODE,
   PLACE;

   private static final AutoCrystalActionPriority[] $VALUES = $values();

   static {
   }

   private static AutoCrystalActionPriority[] $values() {
      AutoCrystalActionPriority[] autoCrystalActionPrioritys = new AutoCrystalActionPriority[]{EXPLODE, null};
      autoCrystalActionPrioritys[1] = PLACE;
      return autoCrystalActionPrioritys;
   }
}
