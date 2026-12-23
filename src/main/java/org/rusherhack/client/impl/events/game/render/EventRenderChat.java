package org.rusherhack.client.impl.events.game.render;

import net.minecraft.client.gui.GuiGraphics;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventRenderChat extends EventCancellable {
   private final GuiGraphics guiGraphics;
   private final int tickCount;
   private final int mouseX;
   private final int mouseY;

   public GuiGraphics getGuiGraphics() {
      return this.guiGraphics;
   }

   public int getTickCount() {
      return this.tickCount;
   }

   public EventRenderChat(GuiGraphics graphics, int n, int n2, int n3) {
      this.guiGraphics = graphics;
      this.tickCount = n;
      this.mouseX = n2;
      this.mouseY = n3;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.PRE;
   }

   public int getMouseY() {
      return this.mouseY;
   }

   public int getMouseX() {
      return this.mouseX;
   }
}
