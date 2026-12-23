package org.rusherhack.client.impl.config;
import org.rusherhack.client.impl.auth.AltAccount;

import com.google.gson.JsonElement;

public final class AltListConfig extends JsonListConfig<AltAccount> {
   public AltListConfig() {
      super("alts");
   }

   public AltAccount parseAltAccount(JsonElement element) {
      return new AltAccount(element.getAsJsonObject());
   }
   public org.rusherhack.client.impl.auth.AltAccount fromJsonElement(com.google.gson.JsonElement _a0) { return this.parseAltAccount(_a0); }
}
