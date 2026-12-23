package org.rusherhack.client.impl.hud;
public enum EntityListHudMode {
   TARGETS,
   WHITELIST,
   BLACKLIST;

   private static final EntityListHudMode[] $VALUES = $values();

   static {
   }

   private static EntityListHudMode[] $values() {
      EntityListHudMode[] entityListHudModes = new EntityListHudMode[]{TARGETS, null, null};
      entityListHudModes[1] = WHITELIST;
      entityListHudModes[2] = BLACKLIST;
      return entityListHudModes;
   }
}
