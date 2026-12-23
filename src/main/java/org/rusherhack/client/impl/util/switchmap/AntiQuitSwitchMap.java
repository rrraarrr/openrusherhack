package org.rusherhack.client.impl.util.switchmap;

import org.rusherhack.client.api.events.client.EventQuit$Reason;

public final class AntiQuitSwitchMap {
   public static final int[] ints = new int[EventQuit$Reason.values().length];

   static {
      try {
         ints[EventQuit$Reason.DISCONNECT.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[EventQuit$Reason.GAME_QUIT.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }
   }
}
