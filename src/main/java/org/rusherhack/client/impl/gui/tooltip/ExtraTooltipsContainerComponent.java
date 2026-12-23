package org.rusherhack.client.impl.gui.tooltip;
import org.rusherhack.client.impl.module.misc.ExtraTooltips;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.core.utils.ColorUtils;

public final class ExtraTooltipsContainerComponent extends ExtraTooltipsShulkerComponentBase {
   public final ExtraTooltips extraTooltips;

   public ExtraTooltipsContainerComponent(ExtraTooltips extraTooltips2) {
      super(extraTooltips2, a -> {
         ItemStack stack = (ItemStack)a;
         if ((Boolean)extraTooltips2.shulkers.getValue() && extraTooltips2.scale2.getValue() > 0.0F && Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock) {
            return true;
         } else {
            return false;
         }
      });
      this.extraTooltips = extraTooltips2;
   }

   @Override
   public int getBackgroundColor() {
      Block block = Block.byItem(this.getItemStack().getItem());
      if ((Boolean)this.extraTooltips.dynamicColor.getValue() && block instanceof ShulkerBoxBlock) {
         int n = ((ShulkerBoxBlock)block).defaultMapColor().col;
         int n2;
         if (block.equals(Blocks.SHULKER_BOX)) {
            n2 = Blocks.PURPLE_SHULKER_BOX.defaultMapColor().col;
         } else {
            if (block.equals(Blocks.PURPLE_SHULKER_BOX)) {
               n = Blocks.SHULKER_BOX.defaultMapColor().col;
            }

            n2 = n;
         }

         return ColorUtils.transparency(n2, this.extraTooltips.color.getAlpha());
      } else {
         return this.extraTooltips.color.getValueRGB();
      }
   }

   @Override
   public List<ItemStack> getContents() {
      return ItemUtils.getContainerItemsFromStack(this.getItemStack());
   }

   @Override
   public float getScale() {
      return this.extraTooltips.scale2.getValue();
   }
}