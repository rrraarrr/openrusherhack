package org.rusherhack.client.impl.util.enums;
import org.rusherhack.client.impl.module.client.HUD;

public enum GreeterDisplayMode {
   OFF,
   CHAT,
   HUD;

   private static final GreeterDisplayMode[] $VALUES = $values();

   private static GreeterDisplayMode[] $values() {
      GreeterDisplayMode[] greeterDisplayModes = new GreeterDisplayMode[]{OFF, null, null};
      greeterDisplayModes[1] = CHAT;
      greeterDisplayModes[2] = HUD;
      return greeterDisplayModes;
   }

   static {
   }
}
