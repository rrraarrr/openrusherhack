package org.rusherhack.client.impl.util.enums;

public enum LogoHudMode {
   LOGO,
   LONG,
   CUSTOM;

   private static final LogoHudMode[] $VALUES = $values();

   private static LogoHudMode[] $values() {
      LogoHudMode[] logoHudModes = new LogoHudMode[]{LOGO, null, null};
      logoHudModes[1] = LONG;
      logoHudModes[2] = CUSTOM;
      return logoHudModes;
   }

   static {
   }
}
