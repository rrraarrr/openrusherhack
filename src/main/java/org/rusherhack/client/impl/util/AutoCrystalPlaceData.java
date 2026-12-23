package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.util.enums.CrystalPlaceResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public record AutoCrystalPlaceData(BlockPos pos, Direction direction, float value, float value2, CrystalPlaceResult crystalPlaceResult) {

   public float getValue2() {
      return this.value2;
   }

   public Direction getDirection() {
      return this.direction;
   }

   public float getValue() {
      return this.value;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public CrystalPlaceResult getCrystalPlaceResult() {
      return this.crystalPlaceResult;
   }
}
