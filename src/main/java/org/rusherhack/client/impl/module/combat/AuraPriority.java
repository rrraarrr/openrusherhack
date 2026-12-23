package org.rusherhack.client.impl.module.combat;
public enum AuraPriority {
   ANGLE,
   DISTANCE,
   HEALTH;

   private static final AuraPriority[] $VALUES = $values();

   private static AuraPriority[] $values() {
      AuraPriority[] auraPrioritys = new AuraPriority[]{ANGLE, null, null};
      auraPrioritys[1] = DISTANCE;
      auraPrioritys[2] = HEALTH;
      return auraPrioritys;
   }

   static {
   }
}
