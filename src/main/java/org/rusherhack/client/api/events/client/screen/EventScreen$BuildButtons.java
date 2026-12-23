package org.rusherhack.client.api.events.client.screen;

import java.util.List;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import org.rusherhack.core.event.stage.Stage;

public final class EventScreen$BuildButtons extends EventScreen {
   private final List<Renderable> buttons;

   public EventScreen$BuildButtons(Screen screen, List<Renderable> list) {
      super(screen);
      this.buttons = list;
   }

   public List<Renderable> getElements() {
      return this.buttons;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.POST;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }
}
