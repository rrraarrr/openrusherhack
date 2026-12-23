package org.rusherhack.client.impl.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.core.serialize.TextSerializable;

public final class UnusedTextSerializable implements TextSerializable {
   private List<String> stringList = new ArrayList<>();

   public String toText() {
      StringBuilder sb = new StringBuilder();
      Iterator it = this.stringList.iterator();

      while (it.hasNext()) {
         String str = (String)it.next();
         sb.append(str).append("\n");
      }

      return sb.toString();
   }

   public void addLines(String... strings) {
      this.stringList.addAll(Arrays.asList(strings));
   }

   public List<String> getNonBlankLines() {
      ArrayList<String> list;
      (list = new ArrayList<String>(this.stringList)).removeIf(String::isBlank);
      return list;
   }

   public boolean fromText(String str) {
      this.stringList.clear();
      String[] strings = str.replace("\r", "").split("\n");
      this.stringList.addAll(Arrays.asList(strings));
      return true;
   }
   public boolean deserialize(java.lang.String _a0) { return this.fromText(_a0); }
   public java.lang.String serialize() { return this.toText(); }
}
