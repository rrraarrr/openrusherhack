package org.rusherhack.client.impl.module.combat;
public enum AuraMode {
   MULTIPLIER,
   TICK;

   private static final AuraMode[] $VALUES = $values();

   static {
   }

   private static AuraMode[] $values() {
      AuraMode[] auraModes = new AuraMode[]{MULTIPLIER, null};
      auraModes[1] = TICK;
      return auraModes;
   }
}
