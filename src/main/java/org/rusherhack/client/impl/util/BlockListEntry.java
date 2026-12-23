package org.rusherhack.client.impl.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import org.rusherhack.core.serialize.JsonSerializable;

public record BlockListEntry(Block block) implements JsonSerializable {

   public JsonElement toJson() {
      JsonObject json = new JsonObject();
      json.addProperty("block", BuiltInRegistries.BLOCK.getKey(this.block).toString());
      return json;
   }

   public boolean fromJson(JsonElement element) {
      return false;
   }

   public Block getBlock() {
      return this.block;
   }
   public boolean deserialize(com.google.gson.JsonElement _a0) { return this.fromJson(_a0); }
   public com.google.gson.JsonElement serialize() { return this.toJson(); }
}
