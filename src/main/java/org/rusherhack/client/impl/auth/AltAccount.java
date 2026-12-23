package org.rusherhack.client.impl.auth;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.rusherhack.client.MojangSessionHelper;
import org.rusherhack.core.serialize.JsonSerializable;

public final class AltAccount implements JsonSerializable {
   public Date date;
   public String password;
   public static final SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
   public String username;
   public boolean favorite = false;
   public String alias;

   public AltAccount(String str, String str2) {
      this.alias = this.username = str;
      this.password = str2;
      this.date = new Date();
   }

   public AltAccount(JsonObject json) {
      this.deserializeAlt(json);
   }

   public boolean deserializeAlt(JsonElement element) {
      if (element.isJsonObject()) {
         JsonObject json;
         JsonObject json2 = json = element.getAsJsonObject();
         this.alias = json.get("alias").getAsString();
         this.username = json.get("username").getAsString();
         this.password = MojangSessionHelper.decrypt(json.get("password").getAsString());
         this.favorite = json2.get("favorite").getAsBoolean();

         try {
            this.date = simpleDateFormat.parse(json.get("last-used").getAsString());
         } catch (Exception e) {
            this.date = new Date();
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean isRefreshToken() {
      return this.password.startsWith("refresh_token:");
   }

   public AltAccount(String str, String str2, String str3, Date date2) {
      this.alias = str3;
      this.username = str;
      this.password = str2;
      this.date = date2;
   }

   public JsonElement serializeAlt() {
      JsonObject json = new JsonObject();
      json.addProperty("alias", this.alias);
      json.addProperty("username", this.username);
      json.addProperty("password", MojangSessionHelper.encrypt(this.password));
      json.addProperty("favorite", this.favorite);
      json.addProperty("last-used", simpleDateFormat.format(this.date));
      return json;
   }

   public String getRefreshToken() {
      return this.password.substring("refresh_token:".length());
   }
   public boolean deserialize(com.google.gson.JsonElement _a0) { return this.deserializeAlt(_a0); }
   public com.google.gson.JsonElement serialize() { return this.serializeAlt(); }
}
