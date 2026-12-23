package org.rusherhack.client.impl.module.combat;
public enum AutoTrapMode {
   ACTIVE,
   UNTIL_MOVE,
   MACRO;

   private static final AutoTrapMode[] $VALUES = $values();

   static {
   }

   private static AutoTrapMode[] $values() {
      AutoTrapMode[] autoTrapModes = new AutoTrapMode[]{ACTIVE, null, null};
      autoTrapModes[1] = UNTIL_MOVE;
      autoTrapModes[2] = MACRO;
      return autoTrapModes;
   }
}
