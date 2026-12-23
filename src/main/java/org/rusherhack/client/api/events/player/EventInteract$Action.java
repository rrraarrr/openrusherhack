package org.rusherhack.client.api.events.player;

public enum EventInteract$Action {
   INTERACT,
   ATTACK,
   INTERACT_AT;

   private static final EventInteract$Action[] $VALUES = $values();

   private static EventInteract$Action[] $values() {
      EventInteract$Action[] actions = new EventInteract$Action[]{INTERACT, null, null};
      actions[1] = ATTACK;
      actions[2] = INTERACT_AT;
      return actions;
   }

   static {
   }
}
