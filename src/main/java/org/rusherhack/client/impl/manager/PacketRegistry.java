package org.rusherhack.client.impl.manager;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Supplier;
import net.minecraft.core.Holder.Reference;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.common.CommonPacketTypes;
import net.minecraft.network.protocol.game.GamePacketTypes;
import net.minecraft.world.phys.BlockHitResult;
import org.rusherhack.client.MappingsHelper;

public final class PacketRegistry {
   public static final HashMap<PacketType<?>, Supplier<String>> SERVERBOUND_PACKETS = new HashMap<>();
   public static final HashMap<PacketType<?>, Supplier<String>> CLIENTBOUND_PACKETS = new HashMap<>();

   static {
      GamePacketTypes gamePacketTypes = new GamePacketTypes();
      CommonPacketTypes commonPacketTypes = new CommonPacketTypes();
      gamePacketTypes.equals(commonPacketTypes);
   }

   public static String formatPacket(Packet<?> packet, boolean flag) {
      ArrayList list = null;
      StringBuilder sb = null;
      Packet packet2 = packet;
      Class cls = packet2.getClass();
      StringBuilder sb2 = new StringBuilder();
      String str = cls.getName().replace(".", "/");
      Object obj = null;
      int n;
      String str2;
      if ((n = (str2 = MappingsHelper.stringMap3.getOrDefault(str, str)).lastIndexOf("/")) >= 0) {
         str2 = str2.substring(n + 1).replace("$", ".");
      }

      sb2.append(str2);
      label54:
      if (flag) {
         ArrayList list2 = new ArrayList();
         Class cls2;
         Class cls3 = cls2 = cls;

         while (true) {
            if (cls3 == null) {
               list = list2;
               break;
            }

            if (cls2 == Packet.class) {
               list = list2;
               break;
            }

            Collections.addAll(list2, cls2.getDeclaredFields());
            cls2 = cls2.getSuperclass();
            cls3 = cls2;
         }

         list.removeIf(a -> Modifier.isStatic(((Field)a).getModifiers()));
         sb2.append(" {\n");
         Iterator it = list2.iterator();

         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            Field field = (Field)it.next();
            field.setAccessible(true);
            sb2.append("  ");
            String name = field.getName();
            String str3 = MappingsHelper.stringMap2.getOrDefault(name, name);
            sb2.append(str3).append(": ");

            label39: {
               try {
                  sb2.append(formatValue(field.get(packet2), 0));
               } catch (IllegalAccessException e) {
                  sb = sb2;
                  break label39;
               }

               sb = sb2;
               if (obj != null) {
                  break label54;
               }
            }

            sb.append("\n");
         }

         sb2.append("}");
      }

      String str4 = sb2.toString();
      if (obj != null) {
      }

      return str4;
   }

   public static String formatValue(Object obj, int n) {
      if (obj == null) {
         return "null";
      }

      String str = "  ".repeat(n);
      if (obj instanceof List list) {
         StringBuilder sb;
         (sb = new StringBuilder()).append(str).append("[\n");
         Iterator it = list.iterator();
         Iterator it2 = it;

         while (it2.hasNext()) {
            it2 = it;
            Object obj2 = it.next();
            StringBuilder sb2 = sb.append(str);
            sb2.append(formatValue(obj2, n + 1)).append("\n");
         }

         sb.append(str).append("]");
         return sb.toString();
      } else if (!(obj instanceof Map map)) {
         if (obj instanceof BlockHitResult hit) {
            StringBuilder sb3;
            (sb3 = new StringBuilder()).append(str).append("{\n");
            sb3.append(str).append("location: ").append(hit.getLocation()).append("\n");
            sb3.append(str).append("blockPos: ").append(hit.getBlockPos()).append("\n");
            sb3.append(str).append("direction: ").append(hit.getDirection()).append("\n");
            sb3.append(str).append("}");
            return sb3.toString();
         } else if (obj instanceof Reference) {
            return ((Reference)obj).key().identifier().toString();
         } else if (obj instanceof Packet packet) {
            return formatPacket(packet, true);
         } else {
            return obj.toString();
         }
      } else {
         StringBuilder sb4;
         (sb4 = new StringBuilder()).append(str).append("{\n");
         Iterator it3 = map.entrySet().iterator();
         Iterator it4 = it3;

         while (it4.hasNext()) {
            Entry entry = (Entry)it3.next();
            it4 = it3;
            sb4.append(str).append(formatValue(entry.getKey(), 0)).append(": ").append(formatValue(entry.getValue(), 0)).append("\n");
         }

         sb4.append(str).append("}");
         return sb4.toString();
      }
   }

   public static void registerClientbound(PacketType<?> packetType) {
      CLIENTBOUND_PACKETS.put(packetType, () -> packetType.id().getPath());
   }

   public static void registerServerbound(PacketType<?> packetType) {
      SERVERBOUND_PACKETS.put(packetType, () -> packetType.id().getPath());
   }
}
