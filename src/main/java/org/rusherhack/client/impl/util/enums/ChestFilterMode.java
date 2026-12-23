package org.rusherhack.client.impl.util.enums;

public enum ChestFilterMode {
   ALL,
   WHITELIST,
   BLACKLIST;

   private static final ChestFilterMode[] $VALUES = $values();

   private static ChestFilterMode[] $values() {
      ChestFilterMode[] chestFilterModes = new ChestFilterMode[]{ALL, null, null};
      chestFilterModes[1] = WHITELIST;
      chestFilterModes[2] = BLACKLIST;
      return chestFilterModes;
   }

   static {
   }
}
