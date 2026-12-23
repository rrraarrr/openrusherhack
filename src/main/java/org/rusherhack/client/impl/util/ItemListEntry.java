package org.rusherhack.client.impl.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import org.rusherhack.core.serialize.JsonSerializable;

public record ItemListEntry(Item item) implements JsonSerializable {

   public JsonElement toJson() {
      JsonObject json = new JsonObject();
      json.addProperty("item", BuiltInRegistries.ITEM.getKey(this.item).toString());
      return json;
   }

   public boolean fromJson(JsonElement element) {
      return false;
   }

   public Item getItem() {
      return this.item;
   }
   public boolean deserialize(com.google.gson.JsonElement _a0) { return this.fromJson(_a0); }
   public com.google.gson.JsonElement serialize() { return this.toJson(); }
}
