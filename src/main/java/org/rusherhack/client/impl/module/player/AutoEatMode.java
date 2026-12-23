package org.rusherhack.client.impl.module.player;
public enum AutoEatMode {
   HUNGER,
   HEALTH,
   BOTH;

   private static final AutoEatMode[] $VALUES = $values();

   private static AutoEatMode[] $values() {
      AutoEatMode[] autoEatModes = new AutoEatMode[]{HUNGER, null, null};
      autoEatModes[1] = HEALTH;
      autoEatModes[2] = BOTH;
      return autoEatModes;
   }

   static {
   }
}
