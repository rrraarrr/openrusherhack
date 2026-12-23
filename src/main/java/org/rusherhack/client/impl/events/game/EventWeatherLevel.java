package org.rusherhack.client.impl.events.game;

import org.rusherhack.core.event.type.EventCancellable;

public final class EventWeatherLevel extends EventCancellable {
   private final WeatherType weatherType;

   public EventWeatherLevel(WeatherType weatherType2) {
      this.weatherType = weatherType2;
   }

   public WeatherType getWeatherType() {
      return this.weatherType;
   }
}
