package org.rusherhack.client.impl.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.rusherhack.client.api.utils.objects.PlayerRelation;
import org.rusherhack.client.api.utils.objects.PlayerRelation$State;

public final class RelationListConfig extends JsonListConfig<PlayerRelation> {
   public RelationListConfig() {
      super("relations");
   }

   public PlayerRelation parseRelation(JsonElement element) {
      JsonObject json = element.getAsJsonObject();
      String str = json.get("username").getAsString();
      String str2 = json.get("alias").getAsString();
      PlayerRelation$State state = PlayerRelation$State.valueOf(json.get("state").getAsString());
      return new PlayerRelation(str, str2, state);
   }
   public org.rusherhack.client.api.utils.objects.PlayerRelation fromJsonElement(com.google.gson.JsonElement _a0) { return this.parseRelation(_a0); }
}
