package org.rusherhack.client.impl.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.core.serialize.TextSerializable;

public final class SpammerMessageEntry implements TextSerializable {
   public List<String> stringList = new ArrayList<>();

   public boolean fromText(String str) {
      this.stringList.clear();
      String[] strings = str.replace("\r", "").split("\n");
      this.stringList.addAll(Arrays.asList(strings));
      this.stringList.removeIf(String::isBlank);
      return true;
   }

   public SpammerMessageEntry() {
      this.stringList.add("Hello World!");
      this.stringList.add("I am using rusherhack!");
      this.stringList.add("https://rusherhack.org/");
   }

   public String toText() {
      StringBuilder sb = new StringBuilder();
      Iterator it = this.stringList.iterator();

      while (it.hasNext()) {
         String str = (String)it.next();
         sb.append(str).append("\n");
      }

      return sb.toString();
   }

   @Override
   public boolean shouldSerialize(boolean flag) {
      if (!flag) {
         return true;
      } else {
         return false;
      }
   }

   public List<String> getLines() {
      return this.stringList;
   }
   public boolean deserialize(java.lang.String _a0) { return this.fromText(_a0); }
   public java.lang.String serialize() { return this.toText(); }
}
