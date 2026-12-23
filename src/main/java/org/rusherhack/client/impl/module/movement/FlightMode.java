package org.rusherhack.client.impl.module.movement;
public enum FlightMode {
   NORMAL,
   CREATIVE;

   private static final FlightMode[] $VALUES = $values();

   static {
   }

   private static FlightMode[] $values() {
      FlightMode[] flightModes = new FlightMode[]{NORMAL, null};
      flightModes[1] = CREATIVE;
      return flightModes;
   }
}
