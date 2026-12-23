package org.rusherhack.client.impl.config;
import org.rusherhack.client.impl.util.SearchEntityEntry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.world.entity.EntityType;

@Deprecated
public final class SearchEntityListConfig extends JsonListConfig<SearchEntityEntry> {
   public SearchEntityEntry parseSearchEntity(JsonElement element) {
      JsonObject json;
      EntityType entityType = EntityType.byString((json = element.getAsJsonObject()).get("entityType").getAsString()).get();
      int n = json.get("color").getAsInt();
      return new SearchEntityEntry(entityType, n);
   }

   public SearchEntityListConfig() {
      super("search", "entities");
   }
   public org.rusherhack.client.impl.util.SearchEntityEntry fromJsonElement(com.google.gson.JsonElement _a0) { return this.parseSearchEntity(_a0); }
}
