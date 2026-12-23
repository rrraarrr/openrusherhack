package org.rusherhack.client.impl.config;
import org.rusherhack.client.impl.util.AutoTraderWhitelistEntry;
import org.rusherhack.client.impl.module.misc.AutoTrader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Iterator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import org.rusherhack.core.logging.ILogger;

public final class AutoTraderConfig extends JsonListConfig<AutoTraderWhitelistEntry> {
   public final AutoTrader autoTrader;

   public void removeEntry(AutoTraderWhitelistEntry autoTraderWhitelistEntry) {
      this.getItems().remove(autoTraderWhitelistEntry);
      AutoTrader.INSTANCE.villagerCache.clear();
   }

   public void clearEntries() {
      this.getItems().clear();
      AutoTrader.INSTANCE.villagerCache.clear();
   }

   public AutoTraderConfig(AutoTrader autoTrader2, String str) {
      super("autotrader", str);
      this.autoTrader = autoTrader2;
   }

   public AutoTraderWhitelistEntry deserializeEntry(JsonElement element) {
      JsonObject json = element.getAsJsonObject();
      Item item = BuiltInRegistries.ITEM.get(Identifier.tryParse(json.get("firstToSell").getAsString())).get().value();
      int n = json.get("firstToSellMaxPrice").getAsInt();
      Item item2 = BuiltInRegistries.ITEM.get(Identifier.tryParse(json.get("secondToSell").getAsString())).get().value();
      int n2 = json.get("secondToSellMaxPrice").getAsInt();
      Item item3 = BuiltInRegistries.ITEM.get(Identifier.tryParse(json.get("toBuy").getAsString())).get().value();
      boolean flag = false;
      Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();
      JsonElement element2;
      if ((element2 = json.get("toBuyEnchants")) instanceof JsonArray) {
         Iterator it = ((JsonArray)element2).iterator();

         while (it.hasNext()) {
            JsonElement element3;
            JsonElement element4 = element3 = (JsonElement)it.next();
            if (!flag) {
               if (!(element4 instanceof JsonObject)) {
                  continue;
               }

               element4 = element3;
            }

            JsonObject json2 = (JsonObject)element4;

            try {
               Identifier id = Identifier.tryParse(json2.get("id").getAsString());
               int n3 = json2.get("level").getAsInt();
               object2IntOpenHashMap.put(ResourceKey.create(Registries.ENCHANTMENT, id), n3);
            } catch (Exception e) {
               ILogger logger = this.autoTrader.getLogger();
               logger.error("Failed to decode enchantment", new Object[]{e});
               if (flag) {
                  break;
               }
            }
         }
      }

      return new AutoTraderWhitelistEntry(item, n, item2, n2, item3, object2IntOpenHashMap, 32767);
   }

   public void addEntry(AutoTraderWhitelistEntry autoTraderWhitelistEntry) {
      super.appendItem(autoTraderWhitelistEntry);
      AutoTrader.INSTANCE.villagerCache.clear();
   }
   public org.rusherhack.client.impl.util.AutoTraderWhitelistEntry fromJsonElement(com.google.gson.JsonElement _a0) { return this.deserializeEntry(_a0); }
   public void appendItem(org.rusherhack.client.impl.util.AutoTraderWhitelistEntry _a0) { this.addEntry(_a0); }
}
