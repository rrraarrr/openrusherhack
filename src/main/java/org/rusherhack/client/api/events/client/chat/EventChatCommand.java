package org.rusherhack.client.api.events.client.chat;

import org.rusherhack.core.event.type.EventCancellable;

public final class EventChatCommand extends EventCancellable {
   private String command;

   public String getCommand() {
      return this.command;
   }

   public void setCommand(String str) {
      this.command = str;
   }

   public EventChatCommand(String str) {
      this.command = str;
   }
}
