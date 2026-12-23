package org.rusherhack.client.api.events.render;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventRenderScreen$Background extends EventCancellable {
   private final GuiGraphics guiGraphics;
   private final Screen screen;

   public EventRenderScreen$Background(Screen screen2, GuiGraphics graphics) {
      this.screen = screen2;
      this.guiGraphics = graphics;
   }

   public GuiGraphics getGraphics() {
      return this.guiGraphics;
   }

   public Screen getScreen() {
      return this.screen;
   }
}
