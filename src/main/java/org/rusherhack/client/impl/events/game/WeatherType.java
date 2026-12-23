package org.rusherhack.client.impl.events.game;

public enum WeatherType {
   RAINSNOW,
   THUNDER;

   private static final WeatherType[] $VALUES = $values();

   static {
   }

   private static WeatherType[] $values() {
      WeatherType[] weatherTypes = new WeatherType[]{RAINSNOW, null};
      weatherTypes[1] = THUNDER;
      return weatherTypes;
   }
}
