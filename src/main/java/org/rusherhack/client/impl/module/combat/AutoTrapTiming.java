package org.rusherhack.client.impl.module.combat;
public enum AutoTrapTiming {
   VANILLA,
   SEQUENTIAL,
   INSTANT;

   private static final AutoTrapTiming[] $VALUES = $values();

   private static AutoTrapTiming[] $values() {
      AutoTrapTiming[] autoTrapTimings = new AutoTrapTiming[]{VANILLA, null, null};
      autoTrapTimings[1] = SEQUENTIAL;
      autoTrapTimings[2] = INSTANT;
      return autoTrapTimings;
   }

   static {
   }
}
