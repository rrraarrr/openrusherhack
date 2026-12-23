package org.rusherhack.client;

import java.io.File;
import java.util.Locale;

public final class TranslateHelper {
   public static final File file;
   public static final File file2 = new File(System.getProperty("user.home"), ".rusherhack");

   public static File getPasswordFile() {
      File file3;
      if ((file3 = new File(file, "password")).exists()) {
         return file3;
      }

      File file4;
      return (file4 = new File(file2, "password")).exists() ? file4 : null;
   }

   public static File getUsernameFile() {
      File file3;
      if ((file3 = new File(file, "username")).exists()) {
         return file3;
      }

      File file4;
      return (file4 = new File(file2, "username")).exists() ? file4 : null;
   }

   static {
      String str = System.getProperty("os.name").toLowerCase(Locale.ROOT);
      File file3 = file2;
      File file4;
      if (str.contains("win")) {
         String str2 = System.getProperty("user.home") + File.separator + "AppData" + File.separator + "Local";
         file4 = new File(str2, "rusherhack");
      } else if (str.contains("linux")) {
         String str3;
         if ((str3 = System.getenv("XDG_DATA_HOME")) == null) {
            str3 = System.getProperty("user.home") + File.separator + ".local" + File.separator + "share";
         }

         file4 = new File(str3, "rusherhack");
      } else {
         if (str.contains("mac")) {
            String str4 = System.getProperty("user.home") + File.separator + "Library" + File.separator + "Application Support";
            file3 = new File(str4, "rusherhack");
         }

         file4 = file3;
      }

      file = file4;
   }
}
