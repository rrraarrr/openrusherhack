package org.rusherhack.client.impl.module.render;
public enum LogoutSpotsMode {
   COORDS,
   DISTANCE,
   NONE;

   private static final LogoutSpotsMode[] $VALUES = $values();

   private static LogoutSpotsMode[] $values() {
      LogoutSpotsMode[] logoutSpotsModes = new LogoutSpotsMode[]{COORDS, null, null};
      logoutSpotsModes[1] = DISTANCE;
      logoutSpotsModes[2] = NONE;
      return logoutSpotsModes;
   }

   static {
   }
}
