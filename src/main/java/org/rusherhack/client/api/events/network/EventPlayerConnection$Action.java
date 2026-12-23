package org.rusherhack.client.api.events.network;

public enum EventPlayerConnection$Action {
   JOIN,
   LEAVE;

   private static final EventPlayerConnection$Action[] $VALUES = $values();

   private static EventPlayerConnection$Action[] $values() {
      EventPlayerConnection$Action[] actions = new EventPlayerConnection$Action[]{JOIN, null};
      actions[1] = LEAVE;
      return actions;
   }

   static {
   }
}
