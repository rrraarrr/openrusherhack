package org.rusherhack.client.impl.render;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.util.Util;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.core.utils.IOUtils;

public final class FontLoader {
   private static final HashMap<String, FontFileEntry> hashMap = new HashMap<>();
   private static boolean loaded = false;
   private static final HashMap<String, FontFamily> hashMap2 = new HashMap<>();

   public static FontFamily getFontFamily(String str) {
      return hashMap2.get(str.toLowerCase());
   }

   public static Iterable<FontFamily> getFontFamilies() {
      return hashMap2.values();
   }

   static {
      List<String> list = List.of("Verdana", "JetBrainsMono-Medium");
      File file;
      (file = new File(RusherHackClient.file2, "fonts")).mkdirs();

      for (String str : list) {
         File file2 = new File(file, str + ".ttf");

         try {
            InputStream inputStream = FontLoader.class.getResourceAsStream("/rusherhack/fonts/" + str + ".ttf");

            try {
               IOUtils.writeToFile(file2, inputStream);
            } catch (Throwable e) {
               Throwable t;
               label34: {
                  label33:
                  if (inputStream != null) {
                     try {
                        inputStream.close();
                     } catch (Throwable e2) {
                        e.addSuppressed(e2);
                        break label33;
                     }

                     t = e;
                     break label34;
                  }

                  t = e;
               }

               throw t;
            }

            if (inputStream != null) {
               inputStream.close();
            }
         } catch (Throwable e3) {
            RusherHackClient.logger.warn("Failed to load bundled font: ", new Object[]{str});
         }
      }
   }

   public static FontFileEntry getFontFile(String str) {
      return hashMap.get(str.toLowerCase());
   }

   public static void loadFonts() {
if (loaded) {
   return;
}
hashMap.clear();
hashMap2.clear();
for (java.nio.file.Path dir : getFontDirectories()) {
   try {
      if (java.nio.file.Files.isDirectory(dir)) {
         try (java.util.stream.Stream<java.nio.file.Path> stream = java.nio.file.Files.walk(dir)) {
            stream.filter(FontLoader::lambda$loadFonts$0).filter(FontLoader::lambda$loadFonts$1).forEach(FontLoader::lambda$loadFonts$2);
         }
      }
      loaded = true;
   } catch (Throwable t) {
      RusherHackClient.logger.error("Error while loading fonts: {0}", new Object[]{t.getMessage(), t});
   }
}
   }

   private static boolean lambda$loadFonts$0(Path path) {
      return java.nio.file.Files.isRegularFile(path);
   }

   private static boolean lambda$loadFonts$1(Path path) {
      return path.toString().toLowerCase().endsWith(".ttf");
   }

   private static void lambda$loadFonts$2(Path path) {
      try {
         java.awt.Font font = java.awt.Font.createFont(0, path.toFile());
         String str = font.getFontName().toLowerCase();
         FontFileEntry fontFileEntry = new FontFileEntry(font, path);
         String str2 = font.getFamily().toLowerCase();
         hashMap.put(str, fontFileEntry);
         FontFamily fontFamily = hashMap2.getOrDefault(str2, new FontFamily(font.getFamily(), null, null, null, null));
         boolean flag = str.contains("bold");
         boolean flag2 = str.contains("italic");
         if (flag && flag2) {
            if (fontFamily.getFontFileEntry3() == null) {
               hashMap2.put(str2, new FontFamily(fontFamily.getName(), fontFamily.getR(), fontFamily.getFontFileEntry(), fontFamily.getFontFileEntry2(), fontFileEntry));
            }
         } else if (flag2) {
            if (fontFamily.getFontFileEntry() == null) {
               hashMap2.put(str2, new FontFamily(fontFamily.getName(), fontFamily.getR(), fontFileEntry, fontFamily.getFontFileEntry2(), fontFamily.getFontFileEntry3()));
            }
         } else if (flag) {
            if (fontFamily.getFontFileEntry2() == null) {
               hashMap2.put(str2, new FontFamily(fontFamily.getName(), fontFamily.getR(), fontFamily.getFontFileEntry(), fontFileEntry, fontFamily.getFontFileEntry3()));
            }
         } else if (fontFamily.getR() == null) {
            hashMap2.put(str2, new FontFamily(fontFamily.getName(), fontFileEntry, fontFamily.getFontFileEntry(), fontFamily.getFontFileEntry2(), fontFamily.getFontFileEntry3()));
         }
      } catch (Exception e) {
         RusherHackClient.logger.warn("Failed to load font: ", new Object[]{path.toFile().getName(), e});
      }
   }

   private static List<Path> getFontDirectories() {
      ArrayList list;
      ArrayList list2 = list = new ArrayList();
      String str = RusherHackClient.file2.getAbsolutePath();
      list2.add(Path.of(str, new String[]{"fonts"}));
      list.add(Path.of(System.getProperty("java.home") + "/lib/fonts", new String[0]));
      switch (FontAtlasBuilder.ints[Util.getPlatform().ordinal()]) {
         case 1:
            String str2 = System.getenv("WINDIR");
            list.add(Path.of(str2, new String[]{"Fonts"}));
            String str3 = System.getenv("APPDATA");
            String[] strings = new String[]{"Microsoft", null, null};
            strings[1] = "Windows";
            strings[2] = "Fonts";
            list.add(Path.of(str3, strings));
            return list;
         case 2:
            String str4 = System.getProperty("user.home");
            String[] strings2 = new String[]{".local", null, null};
            strings2[1] = "share";
            strings2[2] = "fonts";
            list.add(Path.of(str4, strings2));
            String str5 = System.getProperty("user.home");
            list.add(Path.of(str5, new String[]{".fonts"}));
            list.add(Path.of("/usr/share/fonts", new String[0]));
            list.add(Path.of("/usr/local/share/fonts", new String[0]));
            return list;
         case 3:
            String str6 = System.getProperty("user.home");
            String[] strings3 = new String[]{"Library", null};
            strings3[1] = "Fonts";
            list.add(Path.of(str6, strings3));
            list.add(Path.of("/Library", new String[]{"Fonts"}));
            String[] strings4 = new String[]{"Library", null};
            strings4[1] = "Fonts";
            list.add(Path.of("/System", strings4));
         default:
            return list;
      }
   }

   public static Iterable<FontFileEntry> getFontFiles() {
      return hashMap.values();
   }
}
