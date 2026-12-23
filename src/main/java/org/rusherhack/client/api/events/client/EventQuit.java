package org.rusherhack.client.api.events.client;

import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventQuit extends EventCancellable {
   private final EventQuit$Reason reason;

   @Override
   public Stage getPreferredStage() {
      return Stage.POST;
   }

   public EventQuit(EventQuit$Reason reason2) {
      this.reason = reason2;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }

   public EventQuit$Reason getReason() {
      return this.reason;
   }
}
