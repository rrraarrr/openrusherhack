package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.module.misc.AutoTrader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.StringJoiner;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.trading.MerchantOffer;
import org.rusherhack.client.ItemEnchantHelper;
import org.rusherhack.core.serialize.JsonSerializable;

public record AutoTraderWhitelistEntry(Item item, int a, Item item2, int count, Item item3, Object2IntOpenHashMap<ResourceKey<Enchantment>> object2IntOpenHashMap, int count2)
   implements JsonSerializable {

   public Object2IntOpenHashMap<ResourceKey<Enchantment>> getObject2IntOpenHashMap() {
      return this.object2IntOpenHashMap;
   }

   public Item getItem() {
      return this.item;
   }

   public int getCount() {
      return this.count;
   }

   public JsonElement toJson() {
      JsonObject json = new JsonObject();
      json.addProperty("firstToSell", String.valueOf(BuiltInRegistries.ITEM.getKey(this.item)));
      json.addProperty("firstToSellMaxPrice", this.a);
      json.addProperty("secondToSell", String.valueOf(BuiltInRegistries.ITEM.getKey(this.item2)));
      json.addProperty("secondToSellMaxPrice", this.count);
      json.addProperty("toBuy", String.valueOf(BuiltInRegistries.ITEM.getKey(this.item3)));
      JsonArray array = new JsonArray();
      ObjectIterator it;
      ObjectIterator it2 = it = this.object2IntOpenHashMap.object2IntEntrySet().iterator();

      while (it2.hasNext()) {
         Entry entry = (Entry)it.next();
         JsonObject json2;
         (json2 = new JsonObject()).addProperty("id", ((ResourceKey)entry.getKey()).identifier().toString());
         it2 = it;
         json2.addProperty("level", entry.getIntValue());
         array.add(json2);
      }

      json.add("toBuyEnchants", array);
      return json;
   }

   public int getCount2() {
      return this.count2;
   }

   @Override
   public boolean equals(Object obj) {
      return this.matches(obj, false);
   }

   public int getA() {
      return this.a;
   }

   @Override
   public String toString() {
      StringJoiner joiner = new StringJoiner(",");
      Object2IntOpenHashMap object2IntOpenHashMap2 = this.object2IntOpenHashMap;
      ObjectIterator it = this.object2IntOpenHashMap.object2IntEntrySet().iterator();

      while (it.hasNext()) {
         Entry entry;
         ResourceKey<Enchantment> key = (ResourceKey<Enchantment>)(entry = (Entry)it.next()).getKey();
         int n;
         if ((n = entry.getIntValue()) > 0) {
            joiner.add(Enchantment.getFullname(ItemEnchantHelper.getEnchantmentHolder(key).get(), n).getString());
         }
      }

      Object[] args = new Object[6];
      args[0] = this.item.getDescriptionId();
      args[1] = this.item;
      args[2] = this.item2.getDescriptionId();
      args[3] = this.item2;
      args[4] = this.item3.getDescriptionId();
      args[5] = object2IntOpenHashMap2.isEmpty() ? "" : " " + joiner;
      return String.format("[%s %s]&[%s %s]->[%s%s]", args);
   }

   public boolean matches(Object obj, boolean flag) {
      if (obj == this) {
         return true;
      }

      if (obj instanceof AutoTraderWhitelistEntry) {
         AutoTraderWhitelistEntry autoTraderWhitelistEntry;
         if ((autoTraderWhitelistEntry = (AutoTraderWhitelistEntry)obj).item.equals(this.item) && autoTraderWhitelistEntry.item2.equals(this.item2) && autoTraderWhitelistEntry.item3.equals(this.item3)) {
            Object2IntOpenHashMap object2IntOpenHashMap2 = autoTraderWhitelistEntry.object2IntOpenHashMap;
            Object2IntOpenHashMap object2IntOpenHashMap3 = this.object2IntOpenHashMap;
            if (object2IntOpenHashMap2.isEmpty() == object2IntOpenHashMap3.isEmpty() && object2IntOpenHashMap2.equals(object2IntOpenHashMap3)) {
               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else if (obj instanceof MerchantOffer) {
         MerchantOffer merchantOffer;
         MerchantOffer merchantOffer2 = merchantOffer = (MerchantOffer)obj;
         ItemStack stack = merchantOffer2.getCostA();
         ItemStack stack2 = merchantOffer2.getCostB();
         ItemStack stack3 = merchantOffer2.getResult();
         if (stack.is(this.item) && stack2.is(this.item2) && stack3.is(this.item3)) {
            if (stack.getCount() <= this.a && stack2.getCount() <= this.count) {
               if (this.count2 > 0 && merchantOffer.getUses() > this.count2) {
                  return false;
               }

               if (flag) {
                  return true;
               }

               Object2IntOpenHashMap object2IntOpenHashMap4 = AutoTrader.extractEnchantLevels(stack3.getEnchantments());
               Object2IntOpenHashMap object2IntOpenHashMap5 = this.object2IntOpenHashMap;
               if (object2IntOpenHashMap4.size() != object2IntOpenHashMap5.size()) {
                  return false;
               }

               if (object2IntOpenHashMap4.equals(object2IntOpenHashMap5)) {
                  return true;
               }

               ObjectIterator it = object2IntOpenHashMap5.object2IntEntrySet().iterator();

               while (it.hasNext()) {
                  Entry entry;
                  ResourceKey key = (ResourceKey)(entry = (Entry)it.next()).getKey();
                  int n = entry.getIntValue();
                  if (!object2IntOpenHashMap4.containsKey(key)) {
                     return false;
                  }

                  if (n != 0 && object2IntOpenHashMap4.getInt(key) != n) {
                     return false;
                  }
               }

               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public Item getItem2() {
      return this.item2;
   }

   public boolean fromJson(JsonElement element) {
      return false;
   }

   public Item getItem3() {
      return this.item3;
   }
   public boolean deserialize(com.google.gson.JsonElement _a0) { return this.fromJson(_a0); }
   public com.google.gson.JsonElement serialize() { return this.toJson(); }
}
