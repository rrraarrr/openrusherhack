package org.rusherhack.client.impl.module.combat;
public enum AutoSurroundMode {
   ACTIVE,
   UNTIL_MOVE,
   MACRO;

   private static final AutoSurroundMode[] $VALUES = $values();

   static {
   }

   private static AutoSurroundMode[] $values() {
      AutoSurroundMode[] autoSurroundModes = new AutoSurroundMode[]{ACTIVE, null, null};
      autoSurroundModes[1] = UNTIL_MOVE;
      autoSurroundModes[2] = MACRO;
      return autoSurroundModes;
   }
}
