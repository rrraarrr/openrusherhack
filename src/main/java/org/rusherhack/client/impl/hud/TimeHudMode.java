package org.rusherhack.client.impl.hud;
public enum TimeHudMode {
   REAL_LIFE,
   IN_GAME;

   private static final TimeHudMode[] $VALUES = $values();

   private static TimeHudMode[] $values() {
      TimeHudMode[] timeHudModes = new TimeHudMode[]{REAL_LIFE, null};
      timeHudModes[1] = IN_GAME;
      return timeHudModes;
   }

   static {
   }
}
