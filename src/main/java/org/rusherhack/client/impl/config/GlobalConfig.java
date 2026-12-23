package org.rusherhack.client.impl.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map.Entry;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.config.JsonConfiguration;
import org.rusherhack.core.interfaces.IReferenceable;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.serialize.JsonSerializable;

public final class GlobalConfig extends JsonConfiguration implements JsonSerializable {
   private final HashMap<String, JsonSerializable> hashMap;

   public HashMap<String, JsonSerializable> getEntries() {
      return this.hashMap;
   }

   public boolean registerEntry(IReferenceable referenceable) {
      if (referenceable instanceof JsonSerializable jsonSerializable) {
         this.hashMap.put(referenceable.getReferenceKey(), jsonSerializable);
         return true;
      } else {
         return false;
      }
   }

   public boolean unregisterEntry(IReferenceable referenceable) {
      if (referenceable instanceof JsonSerializable) {
         if (!this.hashMap.containsKey(referenceable.getReferenceKey())) {
            return false;
         }

         this.hashMap.remove(referenceable.getReferenceKey());
         return true;
      } else {
         return false;
      }
   }

   public GlobalConfig() {
      super("global-config", RusherHackAPI.getConfigPath().resolve("global.json").toFile());
      int n = -9999;
      this.hashMap = new HashMap<>();
      super.loadPriority = n;
   }

   public boolean fromJson(JsonElement element) {
      boolean flag = false;
      if (!(element instanceof JsonArray array)) {
         return false;
      } else {
         this.hashMap.clear();

         label69:
         for (Object obj : array) {
            label67:
            while (true) {
               JsonElement element2;
               JsonElement element3 = element2 = (JsonElement)obj;
               if (!flag) {
                  if (!(element3 instanceof JsonObject)) {
                     break;
                  }

                  element3 = element2;
               }

               Iterator it = ((JsonObject)element3).entrySet().iterator();

               while (true) {
                  Iterator it2 = it;

                  String str;
                  Entry entry;
                  while (true) {
                     if (!it2.hasNext()) {
                        continue label69;
                     }

                     str = (String)(entry = (Entry)it.next()).getKey();
                     IReferenceable referenceable;
                     obj = referenceable = RusherHackClient.rusherHackClient.getRusherHackRegistry().get(str);
                     if (flag || flag) {
                        continue label67;
                     }

                     if (!flag) {
                        if (obj == null) {
                           this.logger.warn("Failed to find {0} in registry", new Object[]{str});
                           it2 = it;
                           continue;
                        }

                        obj = referenceable;
                     }

                     if (flag) {
                        break;
                     }

                     if (obj instanceof JsonSerializable) {
                        obj = referenceable;
                        break;
                     }

                     this.logger.warn("Found key {0} in registry, but it is not serializable", new Object[]{str});
                     it2 = it;
                  }

                  JsonSerializable jsonSerializable;
                  JsonSerializable jsonSerializable2 = jsonSerializable = (JsonSerializable)obj;

                  try {
                     jsonSerializable2.deserialize((JsonElement)entry.getValue());
                     this.hashMap.put(str, jsonSerializable);
                  } catch (Throwable e) {
                     ILogger logger = this.logger;
                     Object[] args = new Object[]{str, null};
                     args[1] = e;
                     logger.error("Failed to load {0} from global config", args);
                     if (flag) {
                        break label69;
                     }
                  }
               }
            }
         }

         return true;
      }
   }

   public JsonElement toJson() {
      JsonArray array = new JsonArray();
      Iterator it = this.hashMap.entrySet().iterator();

      while (it.hasNext()) {
         Entry entry = (Entry)it.next();
         JsonObject json;
         (json = new JsonObject()).add((String)entry.getKey(), (JsonElement)((JsonSerializable)entry.getValue()).serialize());
         array.add(json);
      }

      return array;
   }
   public boolean deserialize(com.google.gson.JsonElement _a0) { return this.fromJson(_a0); }
   public com.google.gson.JsonElement serialize() { return this.toJson(); }
}
