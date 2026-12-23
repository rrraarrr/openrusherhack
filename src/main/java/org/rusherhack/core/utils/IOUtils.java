package org.rusherhack.core.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;

public final class IOUtils {
   public static final SimpleDateFormat LOG_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneaky(Throwable t) throws E {
      throw (E)t;
   }

   public static void writeToFile(File file, InputStream inputStream) {
      try (FileOutputStream fileOutputStream = new FileOutputStream(file)) {
         fileOutputStream.write(inputStream.readAllBytes());
      } catch (IOException e) {
         throw sneaky(e);
      }
   }

   public static void writeStringToFile(File file, String str, boolean flag, boolean flag2) {
      if (flag) {
         str = str + System.lineSeparator();
      }
      try (FileWriter fileWriter = new FileWriter(file, !flag2)) {
         fileWriter.write(str);
         fileWriter.flush();
      } catch (IOException e) {
         throw new RuntimeException(e);
      }
   }

   public static String toString(InputStream inputStream, boolean flag) {
      StringBuilder sb = new StringBuilder();
      try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream))) {
         String str;
         while ((str = bufferedReader.readLine()) != null) {
            sb.append(str);
            if (flag) {
               sb.append("\n");
            }
         }
      } catch (IOException e) {
         throw sneaky(e);
      }
      return sb.toString();
   }

   public static boolean createFile(File file) {
      try {
         file.getParentFile().mkdirs();
         return file.createNewFile();
      } catch (IOException e) {
         e.printStackTrace();
         return false;
      }
   }

   public static String readStringFromFile(File file, boolean flag) {
      try (FileInputStream fileInputStream = new FileInputStream(file)) {
         return toString(fileInputStream, flag);
      } catch (IOException e) {
         throw sneaky(e);
      }
   }
}
