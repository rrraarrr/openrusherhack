package org.rusherhack.client.impl.module.combat;
public enum CriticalsMode {
   PACKET,
   JUMP,
   MOTION,
   DELAY;

   private static final CriticalsMode[] $VALUES = $values();

   private static CriticalsMode[] $values() {
      CriticalsMode[] criticalsModes = new CriticalsMode[]{PACKET, null, null, null};
      criticalsModes[1] = JUMP;
      criticalsModes[2] = MOTION;
      criticalsModes[3] = DELAY;
      return criticalsModes;
   }

   static {
   }
}
