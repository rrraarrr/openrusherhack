package org.rusherhack.client.impl.module.movement;
public enum ElytraFlyAscend {
   AIM,
   JUMP,
   OFF;

   private static final ElytraFlyAscend[] $VALUES = $values();

   static {
   }

   private static ElytraFlyAscend[] $values() {
      ElytraFlyAscend[] elytraFlyAscends = new ElytraFlyAscend[]{AIM, null, null};
      elytraFlyAscends[1] = JUMP;
      elytraFlyAscends[2] = OFF;
      return elytraFlyAscends;
   }
}
