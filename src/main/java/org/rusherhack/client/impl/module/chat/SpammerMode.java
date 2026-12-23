package org.rusherhack.client.impl.module.chat;
public enum SpammerMode {
   IN_ORDER,
   RANDOM;

   private static final SpammerMode[] $VALUES = $values();

   static {
   }

   private static SpammerMode[] $values() {
      SpammerMode[] spammerModes = new SpammerMode[]{IN_ORDER, null};
      spammerModes[1] = RANDOM;
      return spammerModes;
   }
}
