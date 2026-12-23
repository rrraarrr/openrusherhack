package org.rusherhack.client.impl.module.combat;
public enum AuraTiming {
   VANILLA,
   SEQUENTIAL;

   private static final AuraTiming[] $VALUES = $values();

   static {
   }

   private static AuraTiming[] $values() {
      AuraTiming[] auraTimings = new AuraTiming[]{VANILLA, null};
      auraTimings[1] = SEQUENTIAL;
      return auraTimings;
   }
}
