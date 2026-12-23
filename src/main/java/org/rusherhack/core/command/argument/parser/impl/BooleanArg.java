package org.rusherhack.core.command.argument.parser.impl;

import java.util.ArrayList;
import java.util.List;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class BooleanArg implements IArg<Boolean> {
   public static final String[] TRUE_ALIASES;
   public static final String[] FALSE_ALIASES;

   public Boolean parse(CommandProcessingSink sink, String str) {
      String[] strings = TRUE_ALIASES;
      int n = TRUE_ALIASES.length;

      for (int i = 0; i < n; i++) {
         String str2 = strings[i];
         String str3 = strings[i];
         if (str2.equalsIgnoreCase(str)) {
            return true;
         }
      }

      String[] strings2 = FALSE_ALIASES;
      int n2 = FALSE_ALIASES.length;

      for (int j = 0; j < n2; j++) {
         String str4 = strings2[j];
         String str5 = strings2[j];
         if (str4.equalsIgnoreCase(str)) {
            return false;
         }
      }

      throw new ArgumentException("Invalid boolean: " + str);
   }

   static {
      long[] longs = new long[]{-3240477920602357754L, -3734951836034007034L};
      String[] strings = new String[(int)longs[1]];
      strings[0] = "true";
      strings[1] = "on";
      strings[2] = "enable";
      strings[3] = "enabled";
      strings[4] = "1";
      strings[5] = "yes";
      TRUE_ALIASES = strings;
      strings = new String[(int)longs[0]];
      strings[0] = "false";
      strings[1] = "off";
      strings[2] = "disable";
      strings[3] = "disabled";
      strings[4] = "0";
      strings[5] = "no";
      FALSE_ALIASES = strings;
   }

   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      String[] strings = TRUE_ALIASES;
      int n = TRUE_ALIASES.length;

      for (int i = 0; i < n; i++) {
         String str2;
         if ((str2 = strings[i]).toLowerCase().startsWith(str.toLowerCase())) {
            list.add(str2);
            break;
         }
      }

      String[] strings2 = FALSE_ALIASES;
      int n2 = FALSE_ALIASES.length;

      for (int j = 0; j < n2; j++) {
         String str3;
         if ((str3 = strings2[j]).toLowerCase().startsWith(str.toLowerCase())) {
            list.add(str3);
            return list;
         }
      }

      return list;
   }
}
