package org.rusherhack.client.impl.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import org.rusherhack.core.serialize.JsonSerializable;

public record EntityTypeEntry(EntityType<?> entityType) implements JsonSerializable {

   public boolean fromJson(JsonElement element) {
      return false;
   }

   public JsonElement toJson() {
      JsonObject json = new JsonObject();
      json.addProperty("entityType", BuiltInRegistries.ENTITY_TYPE.getKey(this.entityType).toString());
      return json;
   }

   public EntityType<?> getEntityType() {
      return this.entityType;
   }
   public boolean deserialize(com.google.gson.JsonElement _a0) { return this.fromJson(_a0); }
   public com.google.gson.JsonElement serialize() { return this.toJson(); }
}
