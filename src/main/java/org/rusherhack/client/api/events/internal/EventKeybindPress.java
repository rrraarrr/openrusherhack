package org.rusherhack.client.api.events.internal;

import org.rusherhack.client.api.bind.key.GLFWKey;
import org.rusherhack.client.api.bind.key.KeyboardKey;
import org.rusherhack.client.api.bind.key.MouseKey;
import org.rusherhack.client.api.events.client.input.EventKeyboard;
import org.rusherhack.client.api.events.client.input.EventMouse$Key;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.event.type.Event;

public final class EventKeybindPress extends Event {
   private final EventKeybindPress$Type type;
   private final int keyCode;

   public EventKeybindPress(EventMouse$Key key) {
      this(EventKeybindPress$Type.MOUSE, key.getButton());
   }

   public boolean doesMatch(IKey key) {
      if (!(key instanceof GLFWKey)) {
         return false;
      }

      if (key instanceof KeyboardKey) {
         if (this.type == EventKeybindPress$Type.KEYBOARD && this.keyCode == ((KeyboardKey)key).getKeyCode()) {
            return true;
         } else {
            return false;
         }
      } else if (key instanceof MouseKey) {
         if (this.type == EventKeybindPress$Type.MOUSE && this.keyCode == ((GLFWKey)key).getKeyCode()) {
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public int getKeyCode() {
      return this.keyCode;
   }

   public EventKeybindPress$Type getType() {
      return this.type;
   }

   public EventKeybindPress(EventKeybindPress$Type type2, int n) {
      this.type = type2;
      this.keyCode = n;
   }

   public EventKeybindPress(EventKeyboard event) {
      this(EventKeybindPress$Type.KEYBOARD, event.getKey());
   }
}
