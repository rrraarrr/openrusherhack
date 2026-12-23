package org.rusherhack.client.impl.gui.tooltip;
import org.rusherhack.client.impl.hud.InventoryHud;
import org.rusherhack.client.impl.module.misc.ExtraTooltips;

import java.util.Iterator;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.Globals;

public final class ExtraTooltipsShulkerPreview extends ExtraTooltipsShulkerComponentBase {
   public final ExtraTooltips extraTooltips;

   public ExtraTooltipsShulkerPreview(ExtraTooltips extraTooltips2) {
      super(extraTooltips2, a -> {
         ItemStack stack = (ItemStack)a;
         if ((Boolean)extraTooltips2.bundles.getValue() && stack.getItem() instanceof BundleItem) {
            return true;
         } else {
            return false;
         }
      });
      this.extraTooltips = extraTooltips2;
   }

   @Override
   public int getHeight(Font font) {
      long l = 69473551194088L;
      NonNullList nonNullList = this.getBundleItems();
      int size = nonNullList.size();
      size /= 9;
      byte b;
      if (nonNullList.size() % 9 == 0) {
         b = 0;
      } else {
         b = 1;
      }

      int n = Math.max(1, size + b);
      long l2 = 7648982724665692096L ^ l;
      return 13 + 18 * n;
   }

   public NonNullList<ItemStack> getBundleItems() {
      BundleContents bundleContents = this.getItemStack().getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
      NonNullList nonNullList = NonNullList.withSize(bundleContents.size(), ItemStack.EMPTY);
      int n = 0;

      for (Iterator it = bundleContents.items().iterator(); it.hasNext(); n++) {
         ItemStack stack = (ItemStack)it.next();
         nonNullList.set(n, stack);
      }

      return nonNullList;
   }

   @Override
   public int getBackgroundColor() {
      return this.extraTooltips.color3.getValueRGB();
   }

   @Override
   public void renderTooltipContent(GuiGraphics graphics, Matrix3x2fStack pose, double d, double d2, double d3, double d4) {
      boolean flag = false;
      long l = 86017085015191L;
      double d5 = d3 - d;
      double d6 = d4 - d2;
      pose.pushMatrix();
      pose.translate((float)d, (float)d2);
      pose.scale(this.getScale(), this.getScale());
      NonNullList nonNullList = this.getBundleItems();
      int size = nonNullList.size();
      byte b = 1;
      size /= 9;
      byte b2;
      if (nonNullList.size() % 9 == 0) {
         b2 = 0;
      } else {
         b2 = 1;
      }

      int n = Math.max(1, size + b2);
      if (InventoryHud.identifier != null) {
         int n2 = this.getBackgroundColor();
         graphics.blit(RenderPipelines.GUI_TEXTURED, InventoryHud.identifier, 0, 0, 0.0F, 0.0F, 176, 6, 176, 66, n2);
         long l2 = 5535115570200485645L ^ l;
         byte b3 = 6;

         for (int i = 0; i < n; i++) {
            b = b3;
            b3 += 18;
            graphics.blit(RenderPipelines.GUI_TEXTURED, InventoryHud.identifier, 0, b, 0.0F, 6.0F, 176, 18, 176, 66, n2);
         }

         graphics.blit(RenderPipelines.GUI_TEXTURED, InventoryHud.identifier, 0, b3, 0.0F, 60.0F, 176, 6, 176, 66, n2);
      }

      ItemStack stack = null;

      int n3;
      for (int j = n3 = 0; j < nonNullList.size(); j = ++n3) {
         int n4;
         int n5;
         label72: {
            int n6 = n3 / 9;
            n5 = n3 % 9 * 18 + 8;
            n4 = n6 * 18 + 7;
            j = (int)d5;
            if (j >= n5 - 1 && (int)d5 <= n5 + 16) {
               j = (int)d6;
               if (j >= n4 - 1 && (int)d6 <= n4 + 16) {
                  flag = true;
                  break label72;
               }
            }

            flag = false;
         }

         boolean flag2 = flag;
         ItemStack stack2 = (ItemStack)nonNullList.get(n3);
         if (flag2) {
            if (BundleItem.getSelectedItem(this.getItemStack()) != n3) {
               BundleItem.toggleSelectedItem(this.getItemStack(), n3);
               Globals.mc.player.connection.send(new ServerboundSelectBundleItemPacket(this.extraTooltips.slot.index, n3));
            }

            stack = stack2;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, AbstractContainerScreen.SLOT_HIGHLIGHT_BACK_SPRITE, n5 - 4, n4 - 4, 24, 24);
         }

         if ((Boolean)this.extraTooltips.showRevertedIllegals.getValue() && stack2.getCount() == 0) {
            stack2.setCount(69);
         }

         if (!stack2.isEmpty()
            && (!(Boolean)this.extraTooltips.maps.getValue() || !(Boolean)this.extraTooltips.slot2.getValue() || !this.extraTooltips.renderMapSlotPreview(graphics, stack2, n5, n4))) {
            graphics.renderItem(stack2, n5, n4);
            graphics.renderItemDecorations(Globals.mc.font, stack2, n5, n4, null);
            if ((Boolean)this.extraTooltips.shulkers.getValue() && (Boolean)this.extraTooltips.summary.getValue() && Block.byItem(stack2.getItem()) instanceof ShulkerBoxBlock) {
               this.extraTooltips.renderShulkerSummary(stack2, graphics, n5, n4);
            }
         }
      }

      pose.popMatrix();
      if (stack != null && !stack.isEmpty() && !this.extraTooltips.tooltipLocked) {
         this.extraTooltips.tooltipLocked = true;
         this.extraTooltips.itemStack2 = stack;
         this.extraTooltips.itemStack = stack;
         pose.pushMatrix();
         pose.translate(0.0F, 0.0F);
         this.extraTooltips.renderPart2(graphics, stack, (int)(d + d5), (int)(d2 + d6));
         pose.popMatrix();
         this.extraTooltips.itemStack2 = null;
         this.extraTooltips.tooltipLocked = false;
      }
   }
   public net.minecraft.core.NonNullList getContents() { return this.getBundleItems(); }
}