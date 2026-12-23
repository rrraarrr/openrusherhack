package org.rusherhack.client.impl.util.enums;

public enum CrystalPlaceResult {
   INVALID_BLOCK,
   ABOVE_NOT_EMPTY,
   OUT_OF_RANGE,
   OUT_OF_WALL_RANGE,
   INVALID_FACES,
   ENTITIES_BLOCKING,
   SELF_DAMAGE,
   DAMAGE_RATIO,
   CROSSHAIR_PRIORITY,
   DAMAGE_PRIORITY,
   SUCCESS;

   private static final CrystalPlaceResult[] $VALUES = $values();

   static {
   }

   private static CrystalPlaceResult[] $values() {
      CrystalPlaceResult[] crystalPlaceResults = new CrystalPlaceResult[]{INVALID_BLOCK, null, null, null, null, null, null, null, null, null, null};
      crystalPlaceResults[1] = ABOVE_NOT_EMPTY;
      crystalPlaceResults[2] = OUT_OF_RANGE;
      crystalPlaceResults[3] = OUT_OF_WALL_RANGE;
      crystalPlaceResults[4] = INVALID_FACES;
      crystalPlaceResults[5] = ENTITIES_BLOCKING;
      crystalPlaceResults[6] = SELF_DAMAGE;
      crystalPlaceResults[7] = DAMAGE_RATIO;
      crystalPlaceResults[8] = CROSSHAIR_PRIORITY;
      crystalPlaceResults[9] = DAMAGE_PRIORITY;
      crystalPlaceResults[10] = SUCCESS;
      return crystalPlaceResults;
   }
}
