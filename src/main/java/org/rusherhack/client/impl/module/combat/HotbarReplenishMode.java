package org.rusherhack.client.impl.module.combat;
public enum HotbarReplenishMode {
   WHITELIST,
   BLACKLIST;

   private static final HotbarReplenishMode[] $VALUES = $values();

   static {
   }

   private static HotbarReplenishMode[] $values() {
      HotbarReplenishMode[] hotbarReplenishModes = new HotbarReplenishMode[]{WHITELIST, null};
      hotbarReplenishModes[1] = BLACKLIST;
      return hotbarReplenishModes;
   }
}
