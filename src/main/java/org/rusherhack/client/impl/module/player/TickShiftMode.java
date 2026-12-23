package org.rusherhack.client.impl.module.player;
public enum TickShiftMode {
   NORMAL,
   TIMER;

   private static final TickShiftMode[] $VALUES = $values();

   private static TickShiftMode[] $values() {
      TickShiftMode[] tickShiftModes = new TickShiftMode[]{NORMAL, null};
      tickShiftModes[1] = TIMER;
      return tickShiftModes;
   }

   static {
   }
}
