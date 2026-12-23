package org.rusherhack.client.api.events.client.input;

import org.rusherhack.client.api.utils.objects.PlayerInput$Builder;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.Event;

public final class EventInputTick extends Event {
   private final PlayerInput$Builder input;

   @Override
   public Stage getStage() {
      return super.getStage();
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.POST;
   }

   public EventInputTick(PlayerInput$Builder builder) {
      this.input = builder;
   }

   public PlayerInput$Builder getInput() {
      return this.input;
   }
}
