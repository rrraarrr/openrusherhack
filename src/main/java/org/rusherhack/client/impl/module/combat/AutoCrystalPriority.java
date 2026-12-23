package org.rusherhack.client.impl.module.combat;
public enum AutoCrystalPriority {
   ANGLE,
   DAMAGE,
   DAMAGE_RATIO,
   CRYSTAL_DISTANCE,
   DISTANCE,
   HEALTH;

   private static final AutoCrystalPriority[] $VALUES = $values();

   static {
   }

   private static AutoCrystalPriority[] $values() {
      AutoCrystalPriority[] autoCrystalPrioritys = new AutoCrystalPriority[6];
      autoCrystalPrioritys[0] = ANGLE;
      autoCrystalPrioritys[1] = DAMAGE;
      autoCrystalPrioritys[2] = DAMAGE_RATIO;
      autoCrystalPrioritys[3] = CRYSTAL_DISTANCE;
      autoCrystalPrioritys[4] = DISTANCE;
      autoCrystalPrioritys[5] = HEALTH;
      return autoCrystalPrioritys;
   }
}
