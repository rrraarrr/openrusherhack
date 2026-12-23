package org.rusherhack.client.impl.module.misc;
public enum AntiAimPitch {
   CUSTOM,
   REVERSE,
   DOWN,
   UP,
   STUTTER,
   OFF;

   private static final AntiAimPitch[] $VALUES = $values();

   static {
   }

   private static AntiAimPitch[] $values() {
      AntiAimPitch[] antiAimPitchs = new AntiAimPitch[6];
      antiAimPitchs[0] = CUSTOM;
      antiAimPitchs[1] = REVERSE;
      antiAimPitchs[2] = DOWN;
      antiAimPitchs[3] = UP;
      antiAimPitchs[4] = STUTTER;
      antiAimPitchs[5] = OFF;
      return antiAimPitchs;
   }
}
