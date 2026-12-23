package org.rusherhack.client.impl.module.misc;
public enum PingSpoofDelayMode {
   OUT,
   IN;

   private static final PingSpoofDelayMode[] $VALUES = $values();

   private static PingSpoofDelayMode[] $values() {
      PingSpoofDelayMode[] pingSpoofDelayModes = new PingSpoofDelayMode[]{OUT, null};
      pingSpoofDelayModes[1] = IN;
      return pingSpoofDelayModes;
   }

   static {
   }
}
