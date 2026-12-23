package org.rusherhack.client.impl.module.combat;
public enum AutoCrystalTiming {
   VANILLA,
   SEQUENTIAL,
   ALTERNATE,
   INSTANT;

   private static final AutoCrystalTiming[] $VALUES = $values();

   static {
   }

   private static AutoCrystalTiming[] $values() {
      AutoCrystalTiming[] autoCrystalTimings = new AutoCrystalTiming[]{VANILLA, null, null, null};
      autoCrystalTimings[1] = SEQUENTIAL;
      autoCrystalTimings[2] = ALTERNATE;
      autoCrystalTimings[3] = INSTANT;
      return autoCrystalTimings;
   }
}
