package org.rusherhack.core.interfaces;

public interface INamed {
   default String getDisplayName() {
      return this.getName();
   }

   String getName();

   default String[] getAliases() {
      String name = this.getName();
      String name2 = this.getDisplayName();
      if (name.equals(name2)) {
         return new String[]{name};
      } else {
         String[] strings = new String[]{name, null};
         strings[1] = name2;
         return strings;
      }
   }
}
