package org.rusherhack.client.impl.module.combat;
public enum AutoSurroundTiming {
   VANILLA,
   SEQUENTIAL;

   private static final AutoSurroundTiming[] $VALUES = $values();

   private static AutoSurroundTiming[] $values() {
      AutoSurroundTiming[] autoSurroundTimings = new AutoSurroundTiming[]{VANILLA, null};
      autoSurroundTimings[1] = SEQUENTIAL;
      return autoSurroundTimings;
   }

   static {
   }
}
