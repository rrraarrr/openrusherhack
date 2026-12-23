package org.rusherhack.client.impl.module.player;
public enum PhaseMode {
   SAND,
   DOOR,
   VANILLA,
   PEARL;

   private static final PhaseMode[] $VALUES = $values();

   private static PhaseMode[] $values() {
      PhaseMode[] phaseModes = new PhaseMode[]{SAND, null, null, null};
      phaseModes[1] = DOOR;
      phaseModes[2] = VANILLA;
      phaseModes[3] = PEARL;
      return phaseModes;
   }

   static {
   }
}
