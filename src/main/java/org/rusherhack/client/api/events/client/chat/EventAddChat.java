package org.rusherhack.client.api.events.client.chat;

import net.minecraft.network.chat.Component;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventAddChat extends EventCancellable {
   private Component component;

   public EventAddChat(Component component2) {
      this.component = component2;
   }

   public void setChatComponent(Component component2) {
      this.component = component2;
   }

   public Component getChatComponent() {
      return this.component;
   }
}
