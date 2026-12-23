package org.rusherhack.client.impl.hud;
public enum TimeHudFormat {
   TWELVE,
   TWENTY_FOUR,
   CUSTOM;

   private static final TimeHudFormat[] $VALUES = $values();

   static {
   }

   private static TimeHudFormat[] $values() {
      TimeHudFormat[] timeHudFormats = new TimeHudFormat[]{TWELVE, null, null};
      timeHudFormats[1] = TWENTY_FOUR;
      timeHudFormats[2] = CUSTOM;
      return timeHudFormats;
   }
}
