package org.rusherhack.core.command;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class CommandUtils {
   public static List<String> processArguments(String str, boolean flag) {
      String str2 = str.trim();
      ArrayList list = new ArrayList();
      StringBuilder sb = new StringBuilder();
      boolean flag2 = false;

      for (int i = 0; i < str2.length(); i++) {
         char ch;
         if ((ch = str2.charAt(i)) != '"' && ch != 8220 && ch != 8221) {
            if (ch == ' ' && !flag2) {
               list.add(sb.toString());
               sb.setLength(0);
            } else {
               sb.append(ch);
            }
         } else {
            boolean flag3 = !flag2;

            flag2 = flag3;
            if (!flag) {
               sb.append(ch);
            }
         }
      }

      if (!sb.isEmpty()) {
         list.add(sb.toString());
      }

      return list;
   }

   public static List<String> generateSyntaxList(CommandData data, boolean flag, boolean flag2) {
      return generateSyntaxList(data, flag, flag2, 99);
   }

   public static List<String> generateSyntaxList(CommandData data, boolean flag, boolean flag2, int n) {
      return collectSyntax(data, flag, flag2, n, 0);
   }

   private static List<String> collectSyntax(CommandData data, boolean flag, boolean flag2, int n, int n2) {
      ArrayList list = new ArrayList();
      Iterator it;
      Iterator it2 = it = data.getMethods().iterator();

      while (it2.hasNext()) {
         CommandData$MethodData methodData = (CommandData$MethodData)it.next();
         StringBuilder sb = new StringBuilder();
         if (flag2) {
            for (CommandData data2 = data; data2.getParent() != null; ) {
               sb.insert(0, data2.getParent().getName() + " ");
               data2 = data2.getParent();
            }

            sb.append(data.getName());
         }

         methodData.arguments().forEach(a -> {
            CommandData$ArgumentData argumentData = a;
            String str = argumentData.optional() ? " [%s]" : " <%s>";
            sb.append(String.format(str, new Object[]{argumentData.name()}));
         });
         it2 = it;
         list.add(sb.toString());
      }

      if (flag && n2 < n) {
         Iterator it3;
         it2 = it3 = data.getSubCommands().iterator();

         while (it2.hasNext()) {
            CommandData data3 = (CommandData)it3.next();
            it2 = it3;
            list.addAll(collectSyntax(data3, true, true, n, n2 + 1));
         }
      }

      return list;
   }
}
