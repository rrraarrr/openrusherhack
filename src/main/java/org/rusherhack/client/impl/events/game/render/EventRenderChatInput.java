package org.rusherhack.client.impl.events.game.render;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventRenderChatInput extends EventCancellable {
   private final EditBox editBox;
   private final GuiGraphics guiGraphics;

   public EventRenderChatInput(GuiGraphics graphics, EditBox editBox2) {
      this.guiGraphics = graphics;
      this.editBox = editBox2;
   }

   public GuiGraphics getGuiGraphics() {
      return this.guiGraphics;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }

   public EditBox getEditBox() {
      return this.editBox;
   }
}
