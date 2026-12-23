package org.rusherhack.client.api.events.client.chat;

import org.rusherhack.core.event.type.EventCancellable;

public final class EventChatMessage extends EventCancellable {
   private String message;

   public EventChatMessage(String str) {
      this.message = str;
   }

   public void setMessage(String str) {
      this.message = str;
   }

   public String getMessage() {
      return this.message;
   }
}
