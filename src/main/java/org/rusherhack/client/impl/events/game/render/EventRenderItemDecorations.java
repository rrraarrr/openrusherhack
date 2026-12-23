package org.rusherhack.client.impl.events.game.render;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.core.event.type.Event;

public final class EventRenderItemDecorations extends Event {
   private final int x;
   private final int y;
   private final GuiGraphics guiGraphics;
   private final ItemStack itemStack;
   private final float partialTick;

   public int getX() {
      return this.x;
   }

   public GuiGraphics getGuiGraphics() {
      return this.guiGraphics;
   }

   public float getPartialTick() {
      return this.partialTick;
   }

   public int getY() {
      return this.y;
   }

   public EventRenderItemDecorations(GuiGraphics graphics, int n, int n2, float f, ItemStack stack) {
      this.guiGraphics = graphics;
      this.x = n;
      this.y = n2;
      this.partialTick = f;
      this.itemStack = stack;
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }
}
