package org.rusherhack.client.api.utils.registry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;

public final class EntityTypeRegistry {
   public static final HashMap<String[], EntityType<?>[]> WILD_CARDS = new HashMap<>();
   public static final Map<String, EntityType<?>> ENTITY_TYPES = new HashMap<>();

   static {
      ArrayList list = new ArrayList();

      for (EntityType entityType : BuiltInRegistries.ENTITY_TYPE) {
         ENTITY_TYPES.put(BuiltInRegistries.ENTITY_TYPE.getKey(entityType).getPath(), entityType);
         if (entityType.is(EntityTypeTags.BOAT)) {
            list.add(entityType);
         }
      }

      WILD_CARDS.put(new String[]{"boats"}, (EntityType<?>[])list.toArray(new EntityType[0]));
   }

   public static String getID(EntityType<?> entityType) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(entityType).getPath();
   }

   public static EntityType<?>[] findEntityTypes(String str) {
      String str2;
      if ((str2 = str.toLowerCase()).startsWith("minecraft:")) {
         str2 = str2.substring("minecraft:".length());
      }

      HashSet set = new HashSet();
      Iterator it = ENTITY_TYPES.entrySet().iterator();

      while (it.hasNext()) {
         Entry entry;
         if (((String)(entry = (Entry)it.next()).getKey()).contains(str2)) {
            set.add((EntityType)entry.getValue());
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
               set.addAll(Arrays.asList((EntityType[])entry2.getValue()));
            }
         }
      }

      return (EntityType[])set.toArray(new EntityType[0]);
   }

   public static EntityType<?>[] getEntityTypes(String str) {
      String str2;
      if ((str2 = str.toLowerCase()).startsWith("minecraft:")) {
         str2 = str2.substring("minecraft:".length());
      }

      if (ENTITY_TYPES.containsKey(str2)) {
         return new EntityType[]{ENTITY_TYPES.get(str2)};
      }

      Iterator it = WILD_CARDS.entrySet().iterator();

      while (it.hasNext()) {
         String[] strings;
         Entry entry;
         int n = (strings = (String[])(entry = (Entry)it.next()).getKey()).length;

         for (int i = 0; i < n; i++) {
            String str3 = strings[i];
            if (str2.equalsIgnoreCase(str3)) {
               return (EntityType<?>[])entry.getValue();
            }
         }
      }

      return new EntityType[0];
   }
}
