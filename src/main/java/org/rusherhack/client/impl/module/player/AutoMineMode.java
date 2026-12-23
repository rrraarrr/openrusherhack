package org.rusherhack.client.impl.module.player;
public enum AutoMineMode {
   CONTINUOUS,
   FEET;

   private static final AutoMineMode[] $VALUES = $values();

   private static AutoMineMode[] $values() {
      AutoMineMode[] autoMineModes = new AutoMineMode[]{CONTINUOUS, null};
      autoMineModes[1] = FEET;
      return autoMineModes;
   }

   static {
   }
}
