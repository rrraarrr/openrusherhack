package org.rusherhack.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.SharedConstants;
import org.rusherhack.core.serialize.JsonSerializable;

public final class InternalData implements JsonSerializable {
   private boolean versionChanged;
   private String lastMcVersion;
   private String lastVersion = BuildInfo.VERSION;
   String moduleProfile;

   public JsonElement toJson() {
      JsonObject json = new JsonObject();
      json.addProperty("lastVersion", BuildInfo.VERSION);
      json.addProperty("lastMcVersion", SharedConstants.getCurrentVersion().name());
      json.addProperty("moduleProfile", this.moduleProfile);
      return json;
   }

   public boolean fromJson(JsonElement element) {
      if (element.isJsonObject()) {
         JsonObject json;
         if ((json = element.getAsJsonObject()).has("lastVersion")) {
            this.lastVersion = json.get("lastVersion").getAsString();
            boolean flag = !this.lastVersion.equals(BuildInfo.VERSION);

            this.versionChanged = flag;
         }

         if (json.has("lastMcVersion")) {
            this.lastMcVersion = json.get("lastMcVersion").getAsString();
         }

         if (json.has("moduleProfile")) {
            this.moduleProfile = json.get("moduleProfile").getAsString();
         }

         return true;
      } else {
         return false;
      }
   }

   public InternalData() {
      this.lastMcVersion = SharedConstants.getCurrentVersion().name();
      this.moduleProfile = "construct";
      this.versionChanged = false;
   }

   public void setModuleProfile(String str) {
      this.moduleProfile = str;
   }

   public String getModuleProfile() {
      return this.moduleProfile;
   }
   public boolean deserialize(com.google.gson.JsonElement _a0) { return this.fromJson(_a0); }
   public com.google.gson.JsonElement serialize() { return this.toJson(); }
}
