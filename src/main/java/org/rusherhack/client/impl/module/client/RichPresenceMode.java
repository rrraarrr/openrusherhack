package org.rusherhack.client.impl.module.client;
public enum RichPresenceMode {
   BASIC,
   ADVANCED;

   private static final RichPresenceMode[] $VALUES = $values();

   private static RichPresenceMode[] $values() {
      RichPresenceMode[] richPresenceModes = new RichPresenceMode[]{BASIC, null};
      richPresenceModes[1] = ADVANCED;
      return richPresenceModes;
   }

   static {
   }
}
