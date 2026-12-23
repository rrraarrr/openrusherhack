package org.rusherhack.client.impl.config;
import org.rusherhack.client.impl.util.SearchBlockEntry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

@Deprecated
public final class SearchBlockEntryConfig extends JsonListConfig<SearchBlockEntry> {
   public SearchBlockEntryConfig() {
      super("search", "blocks");
   }

   public SearchBlockEntry parseSearchBlock(JsonElement element) {
      JsonObject json = element.getAsJsonObject();
      Block block = BuiltInRegistries.BLOCK.get(Identifier.tryParse(json.get("block").getAsString())).get().value();
      int n = json.get("color").getAsInt();
      return new SearchBlockEntry(block, n);
   }
   public org.rusherhack.client.impl.util.SearchBlockEntry fromJsonElement(com.google.gson.JsonElement _a0) { return this.parseSearchBlock(_a0); }
}
