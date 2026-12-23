package org.rusherhack.client.api.utils.registry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ItemRegistry {
   public static final HashMap<String[], Item[]> WILD_CARDS = new HashMap<>();
   public static final Map<String, Item> ITEMS = new HashMap<>();

   public static Item[] findItems(String str) {
      String str2;
      if ((str2 = str.toLowerCase()).startsWith("minecraft:")) {
         str2 = str2.substring("minecraft:".length());
      }

      HashSet set = new HashSet();
      Iterator it = ITEMS.entrySet().iterator();

      while (it.hasNext()) {
         Entry entry;
         if (((String)(entry = (Entry)it.next()).getKey()).contains(str2)) {
            set.add((Item)entry.getValue());
         }
      }

      Iterator it2 = WILD_CARDS.entrySet().iterator();

      while (it2.hasNext()) {
         Entry entry2;
         String[] strings;
         int n = (strings = (String[])(entry2 = (Entry)it2.next()).getKey()).length;

         for (int i = 0; i < n; i++) {
            String str3 = strings[i];
            if (str2.contains(str3)) {
               set.addAll(Arrays.asList((Item[])entry2.getValue()));
            }
         }
      }

      return (Item[])set.toArray(new Item[0]);
   }

   public static Item[] getItems(String str) {
      String str2;
      if ((str2 = str.toLowerCase()).startsWith("minecraft:")) {
         str2 = str2.substring("minecraft:".length());
      }

      if (ITEMS.containsKey(str2)) {
         return new Item[]{ITEMS.get(str2)};
      }

      Iterator it = WILD_CARDS.entrySet().iterator();

      while (it.hasNext()) {
         String[] strings;
         Entry entry;
         int n = (strings = (String[])(entry = (Entry)it.next()).getKey()).length;

         for (int i = 0; i < n; i++) {
            String str3 = strings[i];
            if (str2.equalsIgnoreCase(str3)) {
               return (Item[])entry.getValue();
            }
         }
      }

      return new Item[0];
   }

   static {
      for (Iterator it = BuiltInRegistries.ITEM.iterator(); it.hasNext(); ) {
         Item item = (Item)it.next();
         ITEMS.put(BuiltInRegistries.ITEM.getKey(item).getPath(), item);
      }

      BlockRegistry.WILD_CARDS.forEach((a, b) -> {
         String[] strings = a;
         ArrayList list = new ArrayList();
         Block[] blocks = b;
         int n = b.length;

         for (int i = 0; i < n; ) {
            Block block = blocks[i];
            i++;
            list.add(block.asItem());
         }

         WILD_CARDS.put(strings, (Item[])list.toArray(new Item[0]));
      });
   }

   public static String getID(Item item) {
      return BuiltInRegistries.ITEM.getKey(item).getPath();
   }
}
