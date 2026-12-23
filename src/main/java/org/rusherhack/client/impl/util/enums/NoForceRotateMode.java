package org.rusherhack.client.impl.util.enums;

public enum NoForceRotateMode {
   NORMAL,
   WEIRD;

   private static final NoForceRotateMode[] $VALUES = $values();

   private static NoForceRotateMode[] $values() {
      NoForceRotateMode[] noForceRotateModes = new NoForceRotateMode[]{NORMAL, null};
      noForceRotateModes[1] = WEIRD;
      return noForceRotateModes;
   }

   static {
   }
}
