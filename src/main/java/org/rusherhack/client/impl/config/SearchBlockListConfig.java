package org.rusherhack.client.impl.config;
import org.rusherhack.client.impl.util.SearchItemEntry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

@Deprecated
public final class SearchBlockListConfig extends JsonListConfig<SearchItemEntry> {
   public SearchItemEntry parseSearchItem(JsonElement element) {
      JsonObject json = element.getAsJsonObject();
      Item item = BuiltInRegistries.ITEM.get(Identifier.tryParse(json.get("item").getAsString())).get().value();
      int n = json.get("color").getAsInt();
      return new SearchItemEntry(item, n);
   }

   public SearchBlockListConfig() {
      super("search", "items");
   }
   public org.rusherhack.client.impl.util.SearchItemEntry fromJsonElement(com.google.gson.JsonElement _a0) { return this.parseSearchItem(_a0); }
}
