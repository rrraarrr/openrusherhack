package org.rusherhack.client.impl.hud;
public enum OnlineTimeHudFormat {
   LONG,
   SHORT;

   private static final OnlineTimeHudFormat[] $VALUES = $values();

   static {
   }

   private static OnlineTimeHudFormat[] $values() {
      OnlineTimeHudFormat[] onlineTimeHudFormats = new OnlineTimeHudFormat[]{LONG, null};
      onlineTimeHudFormats[1] = SHORT;
      return onlineTimeHudFormats;
   }
}
