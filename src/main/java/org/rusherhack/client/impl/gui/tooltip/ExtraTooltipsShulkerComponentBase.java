package org.rusherhack.client.impl.gui.tooltip;
import org.rusherhack.client.impl.hud.InventoryHud;
import org.rusherhack.client.impl.module.misc.ExtraTooltips;

import java.awt.Color;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.Globals;

public abstract class ExtraTooltipsShulkerComponentBase extends ExtraTooltipsComponentBase {
   public final ExtraTooltips extraTooltips;

   public abstract List<ItemStack> getContents();

   @Override
   public void renderTooltipContent(GuiGraphics graphics, Matrix3x2fStack pose, double d, double d2, double d3, double d4) {
      boolean flag = false;
      double d5 = d3 - d;
      double d6 = d4 - d2;
      pose.pushMatrix();
      pose.translate((float)d, (float)d2);
      pose.scale(this.getScale(), this.getScale());
      if (InventoryHud.identifier != null) {
         int n = this.getBackgroundColor();
         graphics.blit(RenderPipelines.GUI_TEXTURED, InventoryHud.identifier, 0, 0, 0.0F, 0.0F, 176, 66, 176, 66, n);
      }

      ItemStack stack = null;
      List list = this.getContents();

      int n2;
      for (int i = n2 = 0; i < list.size(); i = ++n2) {
         int n3;
         int n4;
         label63: {
            int n5 = n2 / 9;
            n3 = n2 % 9 * 18 + 8;
            n4 = n5 * 18 + 7;
            i = (int)d5;
            if (i >= n3 - 1 && (int)d5 <= n3 + 16) {
               i = (int)d6;
               if (i >= n4 - 1 && (int)d6 <= n4 + 16) {
                  flag = true;
                  break label63;
               }
            }

            flag = false;
         }

         boolean flag2 = flag;
         ItemStack stack2 = (ItemStack)list.get(n2);
         if (flag2) {
            stack = stack2;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, AbstractContainerScreen.SLOT_HIGHLIGHT_BACK_SPRITE, n3 - 4, n4 - 4, 24, 24);
         }

         if ((Boolean)this.extraTooltips.showRevertedIllegals.getValue() && stack2.getCount() == 0) {
            stack2.setCount(69);
         }

         if (!stack2.isEmpty()
            && (!(Boolean)this.extraTooltips.maps.getValue() || !(Boolean)this.extraTooltips.slot2.getValue() || !this.extraTooltips.renderMapSlotPreview(graphics, stack2, n3, n4))) {
            graphics.renderItem(stack2, n3, n4);
            graphics.renderItemDecorations(Globals.mc.font, stack2, n3, n4, null);
            if ((Boolean)this.extraTooltips.shulkers.getValue() && (Boolean)this.extraTooltips.summary.getValue() && Block.byItem(stack2.getItem()) instanceof ShulkerBoxBlock) {
               this.extraTooltips.renderShulkerSummary(stack2, graphics, n3, n4);
            }
         }
      }

      pose.popMatrix();
      if (stack != null && !stack.isEmpty() && !this.extraTooltips.tooltipLocked) {
         this.extraTooltips.tooltipLocked = true;
         this.extraTooltips.itemStack2 = stack;
         pose.pushMatrix();
         pose.translate(0.0F, 0.0F);
         this.extraTooltips.renderPart2(graphics, stack, (int)(d + d5), (int)(d2 + d6));
         pose.popMatrix();
         this.extraTooltips.tooltipLocked = false;
      }

      this.extraTooltips.itemStack2 = null;
   }

   @Override
   public int getHeight(Font font) {
      int n = (int)(66.0F * this.getScale());
      return n + 1;
   }

   @Override
   public int getWidth(Font font) {
      return (int)(176.0F * this.getScale());
   }

   public int getBackgroundColor() {
      return Color.WHITE.getRGB();
   }

   public ExtraTooltipsShulkerComponentBase(ExtraTooltips extraTooltips2, Predicate predicate) {
      super(predicate);
      this.extraTooltips = extraTooltips2;
   }
}
