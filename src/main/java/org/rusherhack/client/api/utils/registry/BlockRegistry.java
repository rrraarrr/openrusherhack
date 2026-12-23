package org.rusherhack.client.api.utils.registry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.SignBlock;

public final class BlockRegistry {
   public static final HashMap<String[], Block[]> WILD_CARDS = new HashMap<>();
   public static final Map<String, Block> BLOCKS = new HashMap<>();

   public static Block[] findBlocks(String str) {
      String str2;
      if ((str2 = str.toLowerCase()).startsWith("minecraft:")) {
         str2 = str2.substring("minecraft:".length());
      }

      HashSet set = new HashSet();
      Iterator it = BLOCKS.entrySet().iterator();

      while (it.hasNext()) {
         Entry entry;
         if (((String)(entry = (Entry)it.next()).getKey()).contains(str2)) {
            set.add((Block)entry.getValue());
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
               set.addAll(Arrays.asList((Block[])entry2.getValue()));
            }
         }
      }

      return (Block[])set.toArray(new Block[0]);
   }

   public static String getID(Block block) {
      return BuiltInRegistries.BLOCK.getKey(block).getPath();
   }

   static {
      ArrayList list = new ArrayList();
      ArrayList list2 = new ArrayList();
      ArrayList list3 = new ArrayList();
      ArrayList list4 = new ArrayList();
      ArrayList list5 = new ArrayList();
      ArrayList list6 = new ArrayList();
      ArrayList list7 = new ArrayList();
      ArrayList list8 = new ArrayList();
      ArrayList list9 = new ArrayList();
      ArrayList list10 = new ArrayList();
      ArrayList list11 = new ArrayList();
      ArrayList list12 = new ArrayList();
      ArrayList list13 = new ArrayList();
      ArrayList list14 = new ArrayList();

      for (Iterator it = BuiltInRegistries.BLOCK.iterator(); it.hasNext(); ) {
         Block block;
         Block block2;
         if ((block = (Block)it.next()) instanceof ChestBlock) {
            block2 = block;
            list8.add(block);
         } else if (block instanceof ShulkerBoxBlock) {
            block2 = block;
            list9.add(block);
         } else if (block instanceof AnvilBlock) {
            block2 = block;
            list10.add(block);
         } else if (block instanceof BedBlock) {
            block2 = block;
            list11.add(block);
         } else if (block instanceof SignBlock) {
            block2 = block;
            list12.add(block);
         } else if (block instanceof AbstractBannerBlock) {
            block2 = block;
            list13.add(block);
         } else {
            if (block instanceof AbstractSkullBlock) {
               list14.add(block);
            }

            block2 = block;
         }

         if (block2.getDescriptionId().endsWith("_ore")) {
            list5.add(block);
         }

         if (block.getDescriptionId().endsWith("_wood")) {
            list.add(block);
         }

         if (block.getDescriptionId().endsWith("_log")) {
            list2.add(block);
            list.add(block);
         }

         if (block.getDescriptionId().endsWith("_planks")) {
            list3.add(block);
            list.add(block);
         }

         if (block.getDescriptionId().endsWith("_sapling")) {
            list4.add(block);
         }

         if (block.getDescriptionId().endsWith("_wool")) {
            list6.add(block);
         }

         if (block.getDescriptionId().endsWith("_terracotta")) {
            list7.add(block);
         }

         BLOCKS.put(BuiltInRegistries.BLOCK.getKey(block).getPath(), block);
      }

      WILD_CARDS.put(new String[]{"wood"}, (Block[])list.toArray(new Block[0]));
      WILD_CARDS.put(new String[]{"wooden_logs"}, (Block[])list2.toArray(new Block[0]));
      WILD_CARDS.put(new String[]{"wooden_planks"}, (Block[])list3.toArray(new Block[0]));
      WILD_CARDS.put(new String[]{"saplings"}, (Block[])list4.toArray(new Block[0]));
      WILD_CARDS.put(new String[]{"ores"}, (Block[])list5.toArray(new Block[0]));
      WILD_CARDS.put(new String[]{"wool"}, (Block[])list6.toArray(new Block[0]));
      WILD_CARDS.put(new String[]{"terracotta"}, (Block[])list7.toArray(new Block[0]));
      HashMap map = WILD_CARDS;
      String[] strings = new String[]{"shulkerboxes", null, null, null};
      strings[1] = "shulkers";
      strings[2] = "shulker";
      strings[3] = "shulkerbox";
      map.put(strings, (Block[])list9.toArray(new Block[0]));
      WILD_CARDS.put(new String[]{"chests"}, (Block[])list8.toArray(new Block[0]));
      WILD_CARDS.put(new String[]{"anvils"}, (Block[])list10.toArray(new Block[0]));
      map = WILD_CARDS;
      strings = new String[]{"beds", null};
      strings[1] = "bed";
      map.put(strings, (Block[])list11.toArray(new Block[0]));
      map = WILD_CARDS;
      strings = new String[]{"signs", null};
      strings[1] = "sign";
      map.put(strings, (Block[])list12.toArray(new Block[0]));
      map = WILD_CARDS;
      strings = new String[]{"banners", null};
      strings[1] = "banner";
      map.put(strings, (Block[])list13.toArray(new Block[0]));
      map = WILD_CARDS;
      strings = new String[]{"heads", null, null, null};
      strings[1] = "head";
      strings[2] = "skulls";
      strings[3] = "skull";
      map.put(strings, (Block[])list14.toArray(new Block[0]));
   }

   public static Block[] getBlocks(String str) {
      String str2;
      if ((str2 = str.toLowerCase()).startsWith("minecraft:")) {
         str2 = str2.substring("minecraft:".length());
      }

      if (BLOCKS.containsKey(str2)) {
         return new Block[]{BLOCKS.get(str2)};
      }

      Iterator it = WILD_CARDS.entrySet().iterator();

      while (it.hasNext()) {
         String[] strings;
         Entry entry;
         int n = (strings = (String[])(entry = (Entry)it.next()).getKey()).length;

         for (int i = 0; i < n; i++) {
            String str3 = strings[i];
            if (str2.equalsIgnoreCase(str3)) {
               return (Block[])entry.getValue();
            }
         }
      }

      return new Block[0];
   }
}
