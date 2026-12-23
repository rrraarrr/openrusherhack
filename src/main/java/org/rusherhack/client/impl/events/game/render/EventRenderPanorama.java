package org.rusherhack.client.impl.events.game.render;

import net.minecraft.client.gui.GuiGraphics;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventRenderPanorama extends EventCancellable {
   private final GuiGraphics guiGraphics;

   public EventRenderPanorama(GuiGraphics graphics) {
      this.guiGraphics = graphics;
   }

   public GuiGraphics getGuiGraphics() {
      return this.guiGraphics;
   }
}
