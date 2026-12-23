package org.rusherhack.client.impl.module.movement;
public enum ElytraFlyMode {
   MULTIPLIER,
   GRIM3,
   GRIM3_OLD;

   private static final ElytraFlyMode[] $VALUES = $values();

   static {
   }

   private static ElytraFlyMode[] $values() {
      ElytraFlyMode[] elytraFlyModes = new ElytraFlyMode[]{MULTIPLIER, null, null};
      elytraFlyModes[1] = GRIM3;
      elytraFlyModes[2] = GRIM3_OLD;
      return elytraFlyModes;
   }
}
