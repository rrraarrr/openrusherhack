package org.rusherhack.client.impl.events.game.render;

import net.minecraft.client.GuiMessage.Line;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess;
import net.minecraft.util.FormattedCharSequence;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventRenderChatLine extends EventCancellable {
   private final Line line;
   private final GuiGraphics guiGraphics;
   private final int x;
   private final FormattedCharSequence formattedCharSequence;
   private final ChatGraphicsAccess chatGraphicsAccess;
   private final int color;
   private final int y;

   public ChatGraphicsAccess getChatGraphicsAccess() {
      return this.chatGraphicsAccess;
   }

   public GuiGraphics getGuiGraphics() {
      return this.guiGraphics;
   }

   public int getX() {
      return this.x;
   }

   public int getColor() {
      return this.color;
   }

   public EventRenderChatLine(ChatGraphicsAccess chatGraphicsAccess2, GuiGraphics graphics, FormattedCharSequence formattedCharSequence2, Line line2, int n, int n2, int n3) {
      super();

      this.chatGraphicsAccess = chatGraphicsAccess2;
      this.guiGraphics = graphics;
      this.formattedCharSequence = formattedCharSequence2;
      this.line = line2;
      this.x = n;
      this.y = n2;
      this.color = n3;
   }

   public int getY() {
      return this.y;
   }

   public FormattedCharSequence getFormattedCharSequence() {
      return this.formattedCharSequence;
   }

   public Line getLine() {
      return this.line;
   }
}
