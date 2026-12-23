package org.rusherhack.client.impl.module.misc;
public enum PingSpoofMode {
   SPOOF,
   DELAY;

   private static final PingSpoofMode[] $VALUES = $values();

   static {
   }

   private static PingSpoofMode[] $values() {
      PingSpoofMode[] pingSpoofModes = new PingSpoofMode[]{SPOOF, null};
      pingSpoofModes[1] = DELAY;
      return pingSpoofModes;
   }
}
