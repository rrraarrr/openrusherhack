package org.rusherhack.client.impl.module.world;
public enum AvoidEndermen {
   OFF,
   AVOID,
   AGGRAVATE;

   private static final AvoidEndermen[] $VALUES = $values();

   static {
   }

   private static AvoidEndermen[] $values() {
      AvoidEndermen[] avoidEndermens = new AvoidEndermen[]{OFF, null, null};
      avoidEndermens[1] = AVOID;
      avoidEndermens[2] = AGGRAVATE;
      return avoidEndermens;
   }
}
