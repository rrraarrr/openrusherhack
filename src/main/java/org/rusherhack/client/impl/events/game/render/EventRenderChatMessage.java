package org.rusherhack.client.impl.events.game.render;

import net.minecraft.client.GuiMessage.Line;
import net.minecraft.client.gui.GuiGraphics;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventRenderChatMessage extends EventCancellable {
   private int x2;
   private final GuiGraphics guiGraphics;
   private int color;
   private final Line line;
   private int y2;
   private int x1;
   private int y1;

   public int getY2() {
      return this.y2;
   }

   public void setX2(int n) {
      this.x2 = n;
   }

   public int getColor() {
      return this.color;
   }

   public void setY2(int n) {
      this.y2 = n;
   }

   public GuiGraphics getGuiGraphics() {
      return this.guiGraphics;
   }

   public int getX2() {
      return this.x2;
   }

   public EventRenderChatMessage(Line line2, GuiGraphics graphics, int n, int n2, int n3, int n4, int n5) {
      this.line = line2;
      this.guiGraphics = graphics;
      this.x1 = n;
      this.y1 = n2;
      this.x2 = n3;
      this.y2 = n4;
      this.color = n5;
   }

   public void setColor(int n) {
      this.color = n;
   }

   public void setX1(int n) {
      this.x1 = n;
   }

   public void setY1(int n) {
      this.y1 = n;
   }

   public Line getLine() {
      return this.line;
   }

   public int getX1() {
      return this.x1;
   }

   public int getY1() {
      return this.y1;
   }
}
