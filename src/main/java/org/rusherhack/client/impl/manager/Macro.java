package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.module.client.HUD;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.core.bind.IBindable;
import org.rusherhack.core.interfaces.INamed;
import org.rusherhack.core.logging.Logger;
import org.rusherhack.core.serialize.JsonSerializable;
import org.rusherhack.core.setting.Setting;

public final class Macro implements JsonSerializable, IBindable, INamed {
   private final List<String> stringList;
   private String name = "unnamed";

   public Macro() {
      this.stringList = new ArrayList<>();
   }

   @Override
   public String getBindReference() {
      return "macro_" + this.name;
   }

   public boolean fromJson(JsonElement element) {
      if (!element.isJsonObject()) {
         return false;
      }

      JsonObject json;
      if (!(json = element.getAsJsonObject()).has("name")) {
         return false;
      }

      this.name = json.get("name").getAsString();
      if (json.has("commands")) {
         json.get("commands").getAsJsonArray().forEach(a -> this.stringList.add(a.getAsString()));
      }

      return true;
   }

   public List<String> getCommands() {
      return this.stringList;
   }

   @Override
   public int hashCode() {
      return this.name.hashCode();
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof Macro ? ((Macro)obj).name.equals(this.name) : false;
   }

   public JsonElement toJson() {
      JsonObject json;
      (json = new JsonObject()).addProperty("name", this.name);
      JsonArray array = new JsonArray();
      this.stringList.forEach(array::add);
      json.add("commands", array);
      return json;
   }

   @Override
   public void onKeybindEvent() {

      try {
         for (String str : this.stringList) {
            RusherHackClient.rusherHackClient.getClientCommandManager().executeCommand(str, (Boolean)HUD.macroOutput.getValue());
         }
      } catch (Exception e) {
         Logger logger = RusherHackClient.logger;
         Object[] args = new Object[]{this.name, null};
         args[1] = e;
         logger.error("Error whilst executing macro {0}", args);
      }
   }

   public void setName(String str) {
      this.name = str;
   }
   public boolean deserialize(com.google.gson.JsonElement _a0) { return this.fromJson(_a0); }
   public com.google.gson.JsonElement serialize() { return this.toJson(); }
}
