package org.rusherhack.client.api.events.client.screen;

import net.minecraft.client.gui.screens.Screen;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventScreen$Change extends EventCancellable {
   private Screen to;
   private final Screen from;

   public EventScreen$Change(Screen screen, Screen screen2) {
      this.from = screen;
      this.to = screen2;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }

   public Screen getFrom() {
      return this.from;
   }

   public Screen getTo() {
      return this.to;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.PRE;
   }

   public void setScreen(Screen screen) {
      this.to = screen;
   }
}
