package org.rusherhack.client.impl.gui.tooltip;
import org.rusherhack.client.impl.module.misc.ExtraTooltips;

import java.awt.Color;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen.BookAccess;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.Globals;

public final class ExtraTooltipsEnderChestComponent extends ExtraTooltipsComponentBase {
   public final ExtraTooltips extraTooltips;

   @Override
   public float getScale() {
      return this.extraTooltips.scale3.getValue();
   }

   @Override
   public int getWidth(Font font) {
      return (int)(145.0F * this.getScale());
   }

   @Override
   public void renderTooltipContent(GuiGraphics graphics, Matrix3x2fStack pose, double d, double d2, double d3, double d4) {
      BookAccess bookAccess = BookAccess.fromItem(this.getItemStack());
      float f = this.getScale();
      pose.pushMatrix();
      pose.translate((float)d, (float)d2);
      pose.scale(f, f);
      graphics.blit(RenderPipelines.GUI_TEXTURED, BookViewScreen.BOOK_LOCATION, 0, 0, 20.0F, 1.0F, 145, 180, 256, 256);
      pose.translate(16.0F, 14.0F);
      graphics.drawWordWrap(Globals.mc.font, bookAccess.getPage(0), 0, 0, 113, Color.BLACK.getRGB(), false);
      pose.popMatrix();
   }

   @Override
   public int getHeight(Font font) {
      int n = (int)(180.0F * this.getScale());
      return n + 1;
   }

   public ExtraTooltipsEnderChestComponent(ExtraTooltips extraTooltips2) {
      super(
         a -> {
            ItemStack stack = a;
            if (!(Boolean)extraTooltips2.books.getValue()
               || !(extraTooltips2.scale3.getValue() > 0.0F)
               || !stack.has(DataComponents.WRITTEN_BOOK_CONTENT) && !stack.has(DataComponents.WRITABLE_BOOK_CONTENT)) {
               return false;
            }

            return true;
         }
      );
      this.extraTooltips = extraTooltips2;
   }
}
