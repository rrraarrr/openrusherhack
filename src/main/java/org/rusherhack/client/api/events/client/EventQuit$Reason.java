package org.rusherhack.client.api.events.client;

public enum EventQuit$Reason {
   GAME_QUIT,
   DISCONNECT;

   private static final EventQuit$Reason[] $VALUES = $values();

   private static EventQuit$Reason[] $values() {
      EventQuit$Reason[] reasons = new EventQuit$Reason[]{GAME_QUIT, null};
      reasons[1] = DISCONNECT;
      return reasons;
   }

   static {
   }
}
