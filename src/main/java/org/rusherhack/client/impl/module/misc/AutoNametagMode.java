package org.rusherhack.client.impl.module.misc;
public enum AutoNametagMode {
   BLACKLIST,
   WHITELIST,
   ALL;

   private static final AutoNametagMode[] $VALUES = $values();

   static {
   }

   private static AutoNametagMode[] $values() {
      AutoNametagMode[] autoNametagModes = new AutoNametagMode[]{BLACKLIST, null, null};
      autoNametagModes[1] = WHITELIST;
      autoNametagModes[2] = ALL;
      return autoNametagModes;
   }
}
