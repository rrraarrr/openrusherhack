package org.rusherhack.client.impl.events.game;

import org.rusherhack.core.event.type.EventCancellable;

public final class EventPlayerIsUsingItem extends EventCancellable {
   private boolean usingItem;

   public void setUsingItem(boolean flag) {
      this.usingItem = flag;
   }

   public EventPlayerIsUsingItem(boolean flag) {
      this.usingItem = flag;
   }

   public boolean isUsingItem() {
      return this.usingItem;
   }
}
