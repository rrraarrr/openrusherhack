package org.rusherhack.client.impl.events.game;

import org.rusherhack.core.event.type.EventCancellable;

public final class EventPlayerPush extends EventCancellable {
   private final PushType pushType;

   public EventPlayerPush(PushType pushType2) {
      this.pushType = pushType2;
   }

   public PushType getPushType() {
      return this.pushType;
   }
}
