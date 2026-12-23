package org.rusherhack.client.api.events.player;

public enum EventTravel$Action {
   MOVE,
   JUMP;

   private static final EventTravel$Action[] $VALUES = $values();

   private static EventTravel$Action[] $values() {
      EventTravel$Action[] actions = new EventTravel$Action[]{MOVE, null};
      actions[1] = JUMP;
      return actions;
   }

   static {
   }
}
