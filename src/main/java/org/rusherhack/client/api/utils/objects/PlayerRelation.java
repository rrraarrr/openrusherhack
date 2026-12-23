package org.rusherhack.client.api.utils.objects;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.rusherhack.core.serialize.JsonSerializable;

public record PlayerRelation(String text, String text2, PlayerRelation$State playerRelation$State) implements JsonSerializable {
   public PlayerRelation$State state() {
      return this.playerRelation$State;
   }

   public String alias() {
      return this.text2;
   }

   public String username() {
      return this.text;
   }

   public JsonElement serialize() {
      JsonObject json = new JsonObject();
      json.addProperty("username", this.text);
      json.addProperty("alias", this.text2);
      json.addProperty("state", this.playerRelation$State.name());
      return json;
   }

   public boolean deserialize(JsonElement element) {
      return false;
   }
}
