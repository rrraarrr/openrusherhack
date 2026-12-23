package org.rusherhack.client;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import org.rusherhack.net.fabricmc.mapping.reader.v2.TinyV2Factory;

public final class MappingsHelper {
   private static boolean loaded = false;
   public static final Map<String, String> stringMap = new HashMap<>();
   public static final Map<String, String> stringMap2 = new HashMap<>();
   public static final File file = new File(RusherHackClient.file2, "cache");
   public static final Map<String, String> stringMap3 = new HashMap<>();
   private static final List<Runnable> runnableList = new ArrayList<>();
   private static final File file2 = new File(file, "mappings");
   private static File file3 = null;

   private static void loadMappingsFile(File file4) {
      Throwable t = null;
      Throwable t2 = null;
      boolean flag = false;

      try {
         FileInputStream fileInputStream = new FileInputStream(file4);

         FileInputStream fileInputStream2;
         try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(fileInputStream));

            try {
               TinyV2Factory.visit(bufferedReader, new TinyMappingVisitor());
               loaded = true;
               Iterator it = runnableList.iterator();

               while (it.hasNext()) {
                  ((Runnable)it.next()).run();
               }
            } catch (Throwable e) {
               label46: {
                  try {
                     bufferedReader.close();
                  } catch (Throwable e2) {
                     t = e2;
                     break label46;
                  }

                  t = e;
                  if (!flag) {
                     throw e;
                  }
               }

               Throwable t3 = t;
               e.addSuppressed(t3);
               throw e;
            }

            bufferedReader.close();
            fileInputStream2 = fileInputStream;
         } catch (Throwable e3) {
            label38: {
               try {
                  fileInputStream.close();
               } catch (Throwable e4) {
                  t2 = e4;
                  break label38;
               }

               t2 = e3;
               if (!flag) {
                  throw e3;
               }
            }

            Throwable t4 = t2;
            e3.addSuppressed(t4);
            throw e3;
         }

         fileInputStream2.close();
      } catch (Throwable e5) {
         RusherHackClient.logger.error("Failed to load mojang mappings", new Object[]{e5});
      }
   }

   public static void onLoaded(Runnable task) {
      if (loaded) {
         task.run();
      } else {
         runnableList.add(task);
      }
   }

   public static void initMappings() {
      stringMap3.clear();
      stringMap.clear();
      stringMap2.clear();
      loaded = false;
      file2.mkdirs();
      String str = SharedConstants.getCurrentVersion().name();
      File file4;
      (file4 = new File(file2, str)).mkdirs();
      file3 = new File(file4, "intermediary2mojmap.tiny");
      if (!file3.exists()) {
         CryptoUtils.submitTask(() -> {});
      } else {
         loadMappingsFile(file3);
      }
   }
}
