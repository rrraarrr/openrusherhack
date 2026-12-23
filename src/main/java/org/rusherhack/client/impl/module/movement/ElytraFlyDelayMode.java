package org.rusherhack.client.impl.module.movement;
public enum ElytraFlyDelayMode {
   DYNAMIC,
   STATIC;

   private static final ElytraFlyDelayMode[] $VALUES = $values();

   static {
   }

   private static ElytraFlyDelayMode[] $values() {
      ElytraFlyDelayMode[] elytraFlyDelayModes = new ElytraFlyDelayMode[]{DYNAMIC, null};
      elytraFlyDelayModes[1] = STATIC;
      return elytraFlyDelayModes;
   }
}
