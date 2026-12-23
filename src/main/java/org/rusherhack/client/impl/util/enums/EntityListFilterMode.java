package org.rusherhack.client.impl.util.enums;

public enum EntityListFilterMode {
   ALL,
   WHITELIST,
   BLACKLIST;

   private static final EntityListFilterMode[] $VALUES = $values();

   private static EntityListFilterMode[] $values() {
      EntityListFilterMode[] entityListFilterModes = new EntityListFilterMode[]{ALL, null, null};
      entityListFilterModes[1] = WHITELIST;
      entityListFilterModes[2] = BLACKLIST;
      return entityListFilterModes;
   }

   static {
   }
}
