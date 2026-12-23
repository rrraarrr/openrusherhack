package org.rusherhack.client.impl.config;
import org.rusherhack.client.impl.util.ItemListEntry;

import com.google.gson.JsonElement;
import java.io.File;
import java.util.Iterator;
import java.util.Optional;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

public final class ItemListConfig extends JsonListConfig<ItemListEntry> {
   public boolean removeItem(Item item) {
      Iterator it = this.getItems().iterator();

      while (it.hasNext()) {
         ItemListEntry itemListEntry;
         if ((itemListEntry = (ItemListEntry)it.next()).item() == item) {
            return this.getItems().remove(itemListEntry);
         }
      }

      return false;
   }

   public boolean containsItem(Item item) {
      Iterator it = this.getItems().iterator();

      while (it.hasNext()) {
         if (((ItemListEntry)it.next()).item() == item) {
            return true;
         }
      }

      return false;
   }

   public void addItem(Item item) {
      this.removeItem(item);
      this.getItems().add(new ItemListEntry(item));
   }

   public ItemListEntry deserializeItem(JsonElement element) {
      String str = element.getAsJsonObject().get("item").getAsString();
      Optional opt = BuiltInRegistries.ITEM.get(Identifier.tryParse(str));
      return new ItemListEntry((Item)((Reference)opt.get()).value());
   }

   public ItemListConfig(String str, File file) {
      super(str, file);
   }

   public ItemListConfig(String str, String str2) {
      super(str, str2);
   }
   public org.rusherhack.client.impl.util.ItemListEntry fromJsonElement(com.google.gson.JsonElement _a0) { return this.deserializeItem(_a0); }
}
