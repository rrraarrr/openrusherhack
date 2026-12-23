package org.rusherhack.client.impl.module.combat;
public enum AutoWebTiming {
   VANILLA,
   SEQUENTIAL;

   private static final AutoWebTiming[] $VALUES = $values();

   static {
   }

   private static AutoWebTiming[] $values() {
      AutoWebTiming[] autoWebTimings = new AutoWebTiming[]{VANILLA, null};
      autoWebTimings[1] = SEQUENTIAL;
      return autoWebTimings;
   }
}
