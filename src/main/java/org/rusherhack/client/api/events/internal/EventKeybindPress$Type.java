package org.rusherhack.client.api.events.internal;

public enum EventKeybindPress$Type {
   KEYBOARD,
   MOUSE;

   private static final EventKeybindPress$Type[] $VALUES = $values();

   static {
   }

   private static EventKeybindPress$Type[] $values() {
      EventKeybindPress$Type[] types = new EventKeybindPress$Type[]{KEYBOARD, null};
      types[1] = MOUSE;
      return types;
   }
}
