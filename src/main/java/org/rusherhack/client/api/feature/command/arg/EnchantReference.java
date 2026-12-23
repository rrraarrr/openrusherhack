package org.rusherhack.client.api.feature.command.arg;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

public record EnchantReference(ResourceKey<Enchantment>[] resourceKeyArray, int[] levels) {
   public ResourceKey<Enchantment>[] enchantments() {
      return this.resourceKeyArray;
   }

   public int[] levels() {
      return this.levels;
   }

   public EnchantReference(ResourceKey<Enchantment> key, int n) {
      this(new ResourceKey[]{key}, new int[]{n});
   }
}
