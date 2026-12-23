package org.rusherhack.client.impl.gui.tooltip;
import org.rusherhack.client.impl.module.misc.ExtraTooltips;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EnderChestBlock;

public final class ExtraTooltipsBundlePreview extends ExtraTooltipsShulkerComponentBase {
   public final ExtraTooltips extraTooltips;

   public ExtraTooltipsBundlePreview(ExtraTooltips extraTooltips2) {
      super(extraTooltips2, a -> {
         ItemStack stack = (ItemStack)a;
         if ((Boolean)extraTooltips2.enderChests.getValue() && Block.byItem(stack.getItem()) instanceof EnderChestBlock) {
            return true;
         } else {
            return false;
         }
      });
      this.extraTooltips = extraTooltips2;
   }

   public NonNullList<ItemStack> getEnderChestItems() {
      NonNullList nonNullList = NonNullList.withSize(27, ItemStack.EMPTY);

      for (int i = 0; i < this.extraTooltips.extraTooltipsShulkerCache.items.size(); ) {
         int n = i;
         nonNullList.set(i++, this.extraTooltips.extraTooltipsShulkerCache.items.get(n));
      }

      return nonNullList;
   }

   @Override
   public int getBackgroundColor() {
      return this.extraTooltips.color2.getValueRGB();
   }
   public net.minecraft.core.NonNullList getContents() { return this.getEnderChestItems(); }
}