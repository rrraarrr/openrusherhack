package org.rusherhack.client.api.system;

public enum Colors$ColorMode {
   STATIC,
   DISTANCE;

   private static final Colors$ColorMode[] $VALUES = $values();

   private static Colors$ColorMode[] $values() {
      Colors$ColorMode[] colorModes = new Colors$ColorMode[]{STATIC, null};
      colorModes[1] = DISTANCE;
      return colorModes;
   }

   static {
   }
}
