package org.rusherhack.client.impl.command.arg;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import org.rusherhack.client.api.bind.key.GLFWConstants;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class KeyArg implements IArg<IKey> {
   public IKey parseKey(CommandProcessingSink sink, String str) {
      if (str.equalsIgnoreCase("NONE")) {
         return NullKey.INSTANCE;
      } else {
         IKey key;
         if ((key = GLFWConstants.fromLabel(str)) instanceof NullKey) {
            throw new ArgumentException("Unknown key: " + str);
         } else {
            return key;
         }
      }
   }

   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      if (str.isBlank()) {
         list.add("KEY");
         list.add("MOUSE");
         return list;
      }

      ObjectIterator it = GLFWConstants.KEYBOARD_MAP.values().iterator();

      while (it.hasNext()) {
         String[] strings = (String[])it.next();
         int n = strings.length;

         for (int i = 0; i < n; ) {
            String str2 = strings[i];
            i++;
            list.add("KEY_" + str2);
         }
      }

      ObjectIterator it2 = GLFWConstants.MOUSE_MAP.values().iterator();

      while (it2.hasNext()) {
         String[] strings2 = (String[])it2.next();
         int n2 = strings2.length;

         for (int j = 0; j < n2; ) {
            String str3 = strings2[j];
            j++;
            list.add("MOUSE_" + str3);
         }
      }

      list.removeIf(a -> {
         String str4 = (String)a;
         if (!str4.replace("_", "").toLowerCase().contains(str.replace("_", "").toLowerCase())) {
            return true;
         } else {
            return false;
         }
      });
      return list;
   }
   public org.rusherhack.core.bind.key.IKey parse(org.rusherhack.core.command.processing.CommandProcessingSink _a0, java.lang.String _a1) { return this.parseKey(_a0, _a1); }
}