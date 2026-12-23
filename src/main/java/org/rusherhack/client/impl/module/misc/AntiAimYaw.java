package org.rusherhack.client.impl.module.misc;
public enum AntiAimYaw {
   REVERSE,
   CUSTOM,
   SPIN,
   JITTER,
   SIDEWAYS,
   OFF;

   private static final AntiAimYaw[] $VALUES = $values();

   private static AntiAimYaw[] $values() {
      AntiAimYaw[] antiAimYaws = new AntiAimYaw[6];
      antiAimYaws[0] = REVERSE;
      antiAimYaws[1] = CUSTOM;
      antiAimYaws[2] = SPIN;
      antiAimYaws[3] = JITTER;
      antiAimYaws[4] = SIDEWAYS;
      antiAimYaws[5] = OFF;
      return antiAimYaws;
   }

   static {
   }
}
