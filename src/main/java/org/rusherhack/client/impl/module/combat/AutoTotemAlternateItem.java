package org.rusherhack.client.impl.module.combat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum AutoTotemAlternateItem {
   CRYSTAL(Items.END_CRYSTAL),
   GAPPLE(Items.ENCHANTED_GOLDEN_APPLE),
   CRAPPLE(Items.GOLDEN_APPLE),
   SHIELD(Items.SHIELD);

   public final Item item;
   private static final AutoTotemAlternateItem[] $VALUES = $values();

   private static AutoTotemAlternateItem[] $values() {
      AutoTotemAlternateItem[] autoTotemAlternateItems = new AutoTotemAlternateItem[]{CRYSTAL, null, null, null};
      autoTotemAlternateItems[1] = GAPPLE;
      autoTotemAlternateItems[2] = CRAPPLE;
      autoTotemAlternateItems[3] = SHIELD;
      return autoTotemAlternateItems;
   }

   AutoTotemAlternateItem(Item item2) {
      this.item = item2;
   }

   static {
   }
}
