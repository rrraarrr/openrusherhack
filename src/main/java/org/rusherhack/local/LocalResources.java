package org.rusherhack.local;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.rusherhack.core.locale.Language;

public final class LocalResources {
   private LocalResources() {
   }

   private static List<String> names() throws IOException {
      try (InputStream inputStream = LocalResources.class.getResourceAsStream("/local-resources/index.txt")) {
         if (inputStream == null) {
            throw new FileNotFoundException("Resource index missing");
         } else {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8).lines().filter(a -> !a.isBlank()).toList();
         }
      }
   }

   public static void install() {
      Path path = Path.of("rusherhack").toAbsolutePath().normalize();

      try {
         for (String str : names()) {
            Path path2 = path.resolve(str).normalize();
            if (!path2.startsWith(path)) {
               throw new IOException("Invalid resource path");
            }

            if (!Files.exists(path2)) {
               Files.createDirectories(path2.getParent());

               try (InputStream inputStream = LocalResources.class.getResourceAsStream("/local-resources/" + str)) {
                  if (inputStream == null) {
                     throw new FileNotFoundException(str);
                  }

                  Files.copy(inputStream, path2);
               }
            }
         }
      } catch (IOException e) {
         throw new IllegalStateException("Could not install resources", e);
      }
   }

   public static String find(String str) throws IOException {
      if (str != null && !str.contains("..") && !str.contains("\\")) {
         for (String str2 : names()) {
            if (str.endsWith("/" + str2) || str.endsWith("/" + Path.of(str2).getFileName())) {
               return str2;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static void languages(Map map) {
      Language language = new Language(Locale.US);
      loadLanguage(language);
      map.put(language, null);
   }

   public static void loadLanguage(Language language) {
      try (InputStream inputStream = LocalResources.class.getResourceAsStream("/local-resources/cache/languages/en-US.lang")) {
         if (inputStream == null) {
            throw new FileNotFoundException("English language resource missing");
         }

         String str;
         try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            while ((str = bufferedReader.readLine()) != null) {
               if (!str.isBlank() && !str.startsWith("#")) {
                  int n = str.indexOf(61);
                  if (n > 0) {
                     language.add(str.substring(0, n), str.substring(n + 1));
                  }
               }
            }
         }
      } catch (IOException e) {
         throw new IllegalStateException("Could not read bundled language", e);
      }
   }
}
