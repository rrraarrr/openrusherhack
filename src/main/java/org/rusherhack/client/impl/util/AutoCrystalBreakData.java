package org.rusherhack.client.impl.util;

import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

public record AutoCrystalBreakData(EndCrystal crystal, float value) {

   public EndCrystal getCrystal() {
      return this.crystal;
   }

   public float getValue() {
      return this.value;
   }
}
