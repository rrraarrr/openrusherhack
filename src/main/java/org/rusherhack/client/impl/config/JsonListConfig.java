package org.rusherhack.client.impl.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.config.JsonConfiguration;
import org.rusherhack.core.serialize.JsonSerializable;

public abstract class JsonListConfig<T extends JsonSerializable> extends JsonConfiguration implements JsonSerializable {
   private final List<T> items = new ArrayList<>();

   public JsonElement toJson() {
      JsonArray array = new JsonArray();
      boolean flag = false;
      Iterator it = this.items.iterator();

      while (true) {
         Iterator it2 = it;

         do {
            if (!it2.hasNext()) {
               return array;
            }

            it2 = it;
         } while (flag);

         JsonSerializable jsonSerializable;
         if ((jsonSerializable = (JsonSerializable)it.next()) != null) {
            try {
               array.add((JsonElement)jsonSerializable.serialize());
            } catch (Exception e) {
               String str = "Failed to serialize list item: " + jsonSerializable;
               RusherHackClient.logger.error(str, new Object[]{e});
               if (flag) {
                  return array;
               }
            }
         }
      }
   }

   public List<T> getItems() {
      return this.items;
   }

   public JsonListConfig(String str) {
      super(RusherHackAPI.getConfigPath().resolve(str + ".json").toFile());
   }

   public JsonListConfig(File file) {
      super(file);
   }

   public void appendItem(T t) {
      this.items.add((T)t);
   }

   public JsonListConfig(String str, String str2) {
      super(str + "/" + str2, RusherHackAPI.getConfigPath().resolve(str).resolve(str2 + ".json").toFile());
   }

   public boolean fromJson(JsonElement element) {
      this.items.clear();
      Iterator it = element.getAsJsonArray().iterator();

      while (it.hasNext()) {
         JsonElement element2 = (JsonElement)it.next();

         try {
            this.items.add(this.fromJsonElement(element2));
         } catch (Exception e) {
            String str = "Failed to deserialize list item: " + element2;
            RusherHackClient.logger.error(str, new Object[]{e});
            return false;
         }
      }

      return true;
   }

   public abstract T fromJsonElement(JsonElement element);

   public JsonListConfig(String str, File file) {
      super(str, file);
   }
   public com.google.gson.JsonElement serialize() { return this.toJson(); }
   public boolean deserialize(com.google.gson.JsonElement _a0) { return this.fromJson(_a0); }
}
