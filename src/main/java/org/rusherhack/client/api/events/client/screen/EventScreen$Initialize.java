package org.rusherhack.client.api.events.client.screen;

import net.minecraft.client.gui.screens.Screen;
import org.rusherhack.core.event.stage.Stage;

public final class EventScreen$Initialize extends EventScreen {
   @Override
   public Stage getStage() {
      return super.getStage();
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.POST;
   }

   public EventScreen$Initialize(Screen screen) {
      super(screen);
   }
}
