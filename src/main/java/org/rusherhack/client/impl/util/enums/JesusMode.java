package org.rusherhack.client.impl.util.enums;

public enum JesusMode {
   SOLID,
   STRICT,
   DOLPHIN,
   BOUNCY;

   private static final JesusMode[] $VALUES = $values();

   private static JesusMode[] $values() {
      JesusMode[] jesusModes = new JesusMode[]{SOLID, null, null, null};
      jesusModes[1] = STRICT;
      jesusModes[2] = DOLPHIN;
      jesusModes[3] = BOUNCY;
      return jesusModes;
   }

   static {
   }
}
