package org.rusherhack.client.impl.config;
import org.rusherhack.client.impl.manager.BindManager;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap.Entry;
import java.util.Iterator;
import org.rusherhack.client.api.bind.key.GLFWConstants;
import org.rusherhack.core.bind.IBindable;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.serialize.JsonSerializable;
import org.rusherhack.core.setting.Setting;

public abstract class BindConfigSection implements JsonSerializable {
   public final BindManager bindManager;

   public JsonElement toJson() {
      long l = 74332593464056L;
      JsonArray array = new JsonArray();
      ObjectIterator it;
      ObjectIterator it2 = it = this.bindManager.getBindRegistry().object2ObjectEntrySet().iterator();

      while (it2.hasNext()) {
         IBindable bindable;
         Entry entry;
         String str = (bindable = (IBindable)(entry = (Entry)it.next()).getKey()).getBindReference();
         if (!this.matchesBind(str)) {
            it2 = it;
         } else {
            JsonObject json = new JsonObject();
            long l2 = 2436103684297345583L ^ l;
            json.addProperty("bindable", str);
            IKey key = (IKey)entry.getValue();
            json.addProperty("key", key.getLabel(true));
            it2 = it;
            this.writeExtraData(bindable, json);
            array.add(json);
         }
      }

      return array;
   }

   public void writeExtraData(IBindable bindable, JsonObject json) {
   }

   public boolean fromJson(JsonElement element) {
      Iterator it = element.getAsJsonArray().iterator();

      while (it.hasNext()) {
         JsonObject json = ((JsonElement)it.next()).getAsJsonObject();
         String str = json.get("bindable").getAsString();
         IKey key = GLFWConstants.fromLabel(json.get("key").getAsString());
         this.bindManager.setBind(str, key);
      }

      return true;
   }

   public BindConfigSection(BindManager bindManager2) {
      this.bindManager = bindManager2;
   }

   public abstract boolean matchesBind(String str);
   public boolean deserialize(com.google.gson.JsonElement _a0) { return this.fromJson(_a0); }
   public com.google.gson.JsonElement serialize() { return this.toJson(); }
}
