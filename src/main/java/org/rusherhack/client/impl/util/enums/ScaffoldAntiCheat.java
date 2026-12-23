package org.rusherhack.client.impl.util.enums;

public enum ScaffoldAntiCheat {
   GRIM,
   NCP,
   OFF;

   private static final ScaffoldAntiCheat[] $VALUES = $values();

   static {
   }

   private static ScaffoldAntiCheat[] $values() {
      ScaffoldAntiCheat[] scaffoldAntiCheats = new ScaffoldAntiCheat[]{GRIM, null, null};
      scaffoldAntiCheats[1] = NCP;
      scaffoldAntiCheats[2] = OFF;
      return scaffoldAntiCheats;
   }
}
