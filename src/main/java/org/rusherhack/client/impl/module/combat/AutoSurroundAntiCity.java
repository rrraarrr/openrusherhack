package org.rusherhack.client.impl.module.combat;
public enum AutoSurroundAntiCity {
   OFF,
   EXPLODE,
   EXPAND;

   private static final AutoSurroundAntiCity[] $VALUES = $values();

   static {
   }

   private static AutoSurroundAntiCity[] $values() {
      AutoSurroundAntiCity[] autoSurroundAntiCitys = new AutoSurroundAntiCity[]{OFF, null, null};
      autoSurroundAntiCitys[1] = EXPLODE;
      autoSurroundAntiCitys[2] = EXPAND;
      return autoSurroundAntiCitys;
   }
}
