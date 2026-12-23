package org.rusherhack.client.impl.util.enums;

public enum ExtraTabSortMode {
   NORMAL,
   FRIENDS,
   PING,
   LENGTH;

   private static final ExtraTabSortMode[] $VALUES = $values();

   private static ExtraTabSortMode[] $values() {
      ExtraTabSortMode[] extraTabSortModes = new ExtraTabSortMode[]{NORMAL, null, null, null};
      extraTabSortModes[1] = FRIENDS;
      extraTabSortModes[2] = PING;
      extraTabSortModes[3] = LENGTH;
      return extraTabSortModes;
   }

   static {
   }
}
