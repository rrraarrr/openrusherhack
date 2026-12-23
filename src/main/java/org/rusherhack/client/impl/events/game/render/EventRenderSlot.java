package org.rusherhack.client.impl.events.game.render;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.inventory.Slot;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventRenderSlot extends EventCancellable {
   private final GuiGraphics guiGraphics;
   private final Slot slot;

   public Slot getSlot() {
      return this.slot;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.POST;
   }

   public GuiGraphics getGuiGraphics() {
      return this.guiGraphics;
   }

   public EventRenderSlot(GuiGraphics graphics, Slot slot2) {
      this.guiGraphics = graphics;
      this.slot = slot2;
   }
}
