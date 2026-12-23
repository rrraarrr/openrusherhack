package org.rusherhack.core.event.type;

import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.setting.Setting;

public class EventCancellable extends Event {
   private boolean cancelled;

   public void setCancelled(boolean flag) {
      this.cancelled = flag;
   }

   public EventCancellable() {
      super();

      this.cancelled = false;
   }

   public boolean isCancelled() {
      return this.cancelled;
   }

   public EventCancellable(Stage stage) {
      super(stage);

      this.cancelled = false;
   }
}
