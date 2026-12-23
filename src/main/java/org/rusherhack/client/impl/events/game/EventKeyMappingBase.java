package org.rusherhack.client.impl.events.game;

import net.minecraft.client.KeyMapping;
import org.rusherhack.core.event.type.Event;

public abstract class EventKeyMappingBase extends Event {
   private final KeyMapping keyMapping;

   public KeyMapping getKeyMapping() {
      return this.keyMapping;
   }

   public EventKeyMappingBase(KeyMapping keyMapping2) {
      this.keyMapping = keyMapping2;
   }
}
