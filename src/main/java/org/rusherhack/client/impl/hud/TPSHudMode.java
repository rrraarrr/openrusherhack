package org.rusherhack.client.impl.hud;
public enum TPSHudMode {
   TICKS,
   TICK_LENGTH;

   private static final TPSHudMode[] $VALUES = $values();

   static {
   }

   private static TPSHudMode[] $values() {
      TPSHudMode[] tpsHudModes = new TPSHudMode[]{TICKS, null};
      tpsHudModes[1] = TICK_LENGTH;
      return tpsHudModes;
   }
}
