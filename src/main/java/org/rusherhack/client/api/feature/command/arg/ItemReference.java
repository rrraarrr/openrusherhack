package org.rusherhack.client.api.feature.command.arg;

import net.minecraft.world.item.Item;

public record ItemReference(Item[] itemArray, String D) {
   public ItemReference(Item item) {
      this(new Item[]{item}, item.getDescriptionId());

   }

   public Item[] items() {
      return this.itemArray;
   }

   public String description() {
      return this.D;
   }
}
