package org.rusherhack.core.utils;

public final class StringUtils {
   public static String toTitleCase(String str) {
      String[] strings = str.toLowerCase().replace("_", " ").split(" ");
      StringBuilder sb = new StringBuilder();
      int n = strings.length;

      for (int i = 0; i < n; ) {
         String str2 = strings[i];
         StringBuilder sb2 = sb.append(str2.substring(0, 1).toUpperCase());
         StringBuilder sb3 = sb2.append(str2.substring(1));
         i++;
         sb3.append(" ");
      }

      return sb.toString().trim();
   }

   public static int levenshteinDistance(String str, String str2) {
      char[] chars = str.toCharArray();
      char[] chars2;
      int n = (chars2 = str2.toCharArray()).length;
      int[] ints = new int[n + 1];
      int n2;
      int n3 = n2 = 0;

      while (true) {
         n = chars2.length;
         if (n3 >= n + 1) {
            int n4;
            n3 = n4 = 1;

            while (true) {
               n = chars.length;
               if (n3 >= n + 1) {
                  return ints[chars2.length];
               }

               n3 = chars2.length;
               int n5 = 1;
               int[] ints2;
               int[] ints3 = ints2 = new int[n3 + 1];
               n3 = 1;
               ints3[0] = n4;
               int n6 = 1;

               while (true) {
                  n = chars2.length;
                  if (n3 >= n + 1) {
                     n4++;
                     ints = ints2;
                     n3 = n4;
                     break;
                  }

                  n5 = ints[n6];
                  int n7 = n5 + 1;
                  int n8 = ints2[n6 - 1];
                  int n9 = n8 + 1;
                  int n10 = ints[n6 - 1];
                  char ch = chars[n4 - 1];
                  if (ch != chars2[n6 - 1]) {
                     n10++;
                  }

                  n = n6;
                  n8 = Math.min(Math.min(n7, n9), n10);
                  n6++;
                  ints2[n] = n8;
                  n3 = n6;
               }
            }
         }

         ints[n2] = n2++;
         n3 = n2;
      }
   }
}
