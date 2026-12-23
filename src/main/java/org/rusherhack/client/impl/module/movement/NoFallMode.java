package org.rusherhack.client.impl.module.movement;
public enum NoFallMode {
   PACKET,
   GRIM,
   NEW_GRIM,
   ANTI,
   TP,
   LEGIT;

   private static final NoFallMode[] $VALUES = $values();

   static {
   }

   private static NoFallMode[] $values() {
      NoFallMode[] noFallModes = new NoFallMode[6];
      noFallModes[0] = PACKET;
      noFallModes[1] = GRIM;
      noFallModes[2] = NEW_GRIM;
      noFallModes[3] = ANTI;
      noFallModes[4] = TP;
      noFallModes[5] = LEGIT;
      return noFallModes;
   }
}
