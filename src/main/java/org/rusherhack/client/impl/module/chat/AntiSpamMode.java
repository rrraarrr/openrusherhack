package org.rusherhack.client.impl.module.chat;
public enum AntiSpamMode {
   IGNORE,
   HIDE;

   private static final AntiSpamMode[] $VALUES = $values();

   static {
   }

   private static AntiSpamMode[] $values() {
      AntiSpamMode[] antiSpamModes = new AntiSpamMode[]{IGNORE, null};
      antiSpamModes[1] = HIDE;
      return antiSpamModes;
   }
}
