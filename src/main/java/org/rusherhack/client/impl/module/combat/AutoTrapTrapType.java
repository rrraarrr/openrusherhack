package org.rusherhack.client.impl.module.combat;
public enum AutoTrapTrapType {
   NORMAL,
   MINIMAL,
   EXPOSED;

   private static final AutoTrapTrapType[] $VALUES = $values();

   static {
   }

   private static AutoTrapTrapType[] $values() {
      AutoTrapTrapType[] autoTrapTrapTypes = new AutoTrapTrapType[]{NORMAL, null, null};
      autoTrapTrapTypes[1] = MINIMAL;
      autoTrapTrapTypes[2] = EXPOSED;
      return autoTrapTrapTypes;
   }
}
