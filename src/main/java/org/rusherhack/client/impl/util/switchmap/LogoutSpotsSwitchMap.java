package org.rusherhack.client.impl.util.switchmap;

import org.rusherhack.client.api.events.network.EventPlayerConnection$Action;

public final class LogoutSpotsSwitchMap {
   public static final int[] ints = new int[EventPlayerConnection$Action.values().length];

   static {
      try {
         ints[EventPlayerConnection$Action.LEAVE.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[EventPlayerConnection$Action.JOIN.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }
   }
}
