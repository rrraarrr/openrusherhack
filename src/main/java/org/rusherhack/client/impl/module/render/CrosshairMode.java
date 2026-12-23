package org.rusherhack.client.impl.module.render;
public enum CrosshairMode {
   CSGO,
   DEBUG;

   private static final CrosshairMode[] $VALUES = $values();

   private static CrosshairMode[] $values() {
      CrosshairMode[] crosshairModes = new CrosshairMode[]{CSGO, null};
      crosshairModes[1] = DEBUG;
      return crosshairModes;
   }

   static {
   }
}
