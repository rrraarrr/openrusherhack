package org.rusherhack.client.impl.module.movement;
public enum NoSlowMode {
   NEW_GRIM,
   GRIM,
   NCP,
   VANILLA;

   private static final NoSlowMode[] $VALUES = $values();

   static {
   }

   private static NoSlowMode[] $values() {
      NoSlowMode[] noSlowModes = new NoSlowMode[]{NEW_GRIM, null, null, null};
      noSlowModes[1] = GRIM;
      noSlowModes[2] = NCP;
      noSlowModes[3] = VANILLA;
      return noSlowModes;
   }
}
