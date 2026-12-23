package org.rusherhack.client.api.events.client.screen;

import net.minecraft.client.gui.screens.Screen;
import org.rusherhack.core.event.type.Event;

public abstract class EventScreen extends Event {
   private final Screen screen;

   public Screen getScreen() {
      return this.screen;
   }

   public EventScreen(Screen screen2) {
      this.screen = screen2;
   }
}
