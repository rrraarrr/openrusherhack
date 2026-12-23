package org.rusherhack.client.impl.util;

import net.minecraft.world.entity.npc.villager.VillagerData;

public record AutoTraderVillagerCache(long time, VillagerData villagerData) {

   public VillagerData getVillagerData() {
      return this.villagerData;
   }

   public long getTime() {
      return this.time;
   }
}
