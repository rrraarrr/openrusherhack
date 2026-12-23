package org.rusherhack.client.impl.config;
import org.rusherhack.client.impl.manager.BindManager;
import org.rusherhack.client.impl.manager.Macro;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Iterator;
import org.rusherhack.client.api.bind.key.GLFWConstants;
import org.rusherhack.core.bind.IBindable;
import org.rusherhack.core.bind.key.IKey;

public final class BindComboSerializer extends BindConfigSection {
   public final BindManager bindManager;

   @Override
   public boolean matchesBind(String str) {
      return str.toLowerCase().startsWith("macro_");
   }

   public BindComboSerializer(BindManager bindManager2) {
      super(bindManager2);
      this.bindManager = bindManager2;
   }

   @Override
   public boolean fromJson(JsonElement element) {
      Iterator it = element.getAsJsonArray().iterator();

      while (it.hasNext()) {
         JsonObject json;
         JsonObject json2 = json = ((JsonElement)it.next()).getAsJsonObject();
         String str = json2.get("bindable").getAsString();
         IKey key = GLFWConstants.fromLabel(json2.get("key").getAsString());
         if (!str.startsWith("macro_")) {
         } else {
            String str2 = str.substring("macro_".length());
            Macro macro = new Macro();
            macro.setName(str2);
            this.bindManager.register(macro, key);
            macro.fromJson(json.get("macro"));
         }
      }

      return true;
   }

   @Override
   public void writeExtraData(IBindable bindable, JsonObject json) {
      if (bindable instanceof Macro macro) {
         json.add("macro", macro.toJson());
      }
   }
   public boolean deserialize(com.google.gson.JsonElement _a0) { return this.fromJson(_a0); }
}
