package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.util.enums.AutoSorterMatchMode;
import org.rusherhack.client.impl.module.misc.AutoSorter;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.core.utils.ColorUtils;

public final class AutoSorterChestGroup extends AutoSorterChest {
   private List<ItemStack> itemStackList;
   public final AutoSorter autoSorter;
   private ItemStack itemStack;

   public boolean isFull() {
      Iterator it = this.getItemStackList().iterator();

      while (it.hasNext()) {
         if (((ItemStack)it.next()).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   private boolean shulkerContentsMatch(List<ItemStack> list, List<ItemStack> list2) {
      if (list.size() != list2.size()) {
         return false;
      }

      for (int i = 0; i < list2.size(); i++) {
         ItemStack stack = (ItemStack)list2.get(i);
         ItemStack stack2 = (ItemStack)list.get(i);
         if (!ItemStack.isSameItem(stack, stack2)) {
            return false;
         }

         ItemEnchantments itemEnchantments = stack.getEnchantments();
         ItemEnchantments itemEnchantments2 = stack2.getEnchantments();
         if (!itemEnchantments.equals(itemEnchantments2)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public void renderBox(IRenderer3D renderer) {
      super.renderBox(renderer);
   }

   public void updateReferenceItem() {
      if ((Boolean)this.autoSorter.booleanSetting.getValue()) {
         AutoSorter.getLogger(this.autoSorter).info(System.currentTimeMillis() + " update reference item");
      }

      this.itemStack = null;
      this.itemStackList = null;
      Iterator it;
      if ((it = this.getNonEmptyItems().iterator()).hasNext()) {
         ItemStack stack = (ItemStack)it.next();
         this.itemStack = stack;
      }

      Profiler.get().push("autosorter.update_reference_item");
      if (this.itemStack != null && Block.byItem(this.itemStack.getItem()) instanceof ShulkerBoxBlock) {
         this.itemStackList = ItemUtils.getContainerItemsFromStack(this.itemStack);
      }

      Profiler.get().pop();
   }

   public AutoSorterChestGroup(AutoSorter autoSorter2, BlockPos pos, List list) {
      super(pos, list);
      this.autoSorter = autoSorter2;
      this.itemStack = null;
      this.itemStackList = null;
      this.updateReferenceItem();
   }

   public boolean matchesItem(ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      }

      if (this.isFull()) {
         return false;
      }

      if (this.itemStack != null && !this.itemStack.isEmpty()) {
         boolean flag = Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock;
         boolean flag2 = Block.byItem(this.itemStack.getItem()) instanceof ShulkerBoxBlock;
         switch ((AutoSorterMatchMode)this.autoSorter.sortMode.getValue()) {
            case ITEM:
               if (flag && flag2) {
                  Item item = null;
                  Iterator it = this.itemStackList.iterator();

                  while (it.hasNext()) {
                     ItemStack stack2;
                     if (!(stack2 = (ItemStack)it.next()).isEmpty()) {
                        if (item == null) {
                           item = stack2.getItem();
                        } else if (item != stack2.getItem()) {
                           return false;
                        }
                     }
                  }

                  if (item == null) {
                     return false;
                  }

                  List list = ItemUtils.getContainerItemsFromStack(stack);
                  boolean flag3 = false;
                  Iterator it2 = list.iterator();

                  while (it2.hasNext()) {
                     ItemStack stack3;
                     if ((stack3 = (ItemStack)it2.next()).isEmpty()) {
                     } else {
                        if (stack3.getItem() != item) {
                           return false;
                        }

                        flag3 = true;
                     }
                  }

                  return flag3;
               }

               return ItemStack.isSameItem(this.itemStack, stack);
            case EXACT:
               if (flag && flag2) {
                  return this.shulkerContentsMatch(ItemUtils.getContainerItemsFromStack(stack), this.itemStackList);
               }

               return ItemStack.isSameItemSameComponents(this.itemStack, stack);
            default:
               if (ItemStack.isSameItem(this.itemStack, stack)) {
                  return true;
               } else {
                  return false;
               }
         }
      } else {
         return false;
      }
   }

   @Override
   public int getOutlineColor() {
      return ColorUtils.transparency(Color.GREEN.getRGB(), 0.25F);
   }

   @Override
   public void renderItems(PoseStack poseStack) {
      if (this.itemStack != null && !this.itemStack.isEmpty()) {
         Vec3 vec = Globals.mc.gameRenderer.getMainCamera().position();
         double d = this.blockPos.getX() + 0.5;
         double d2 = this.blockPos.getY() + 0.8;
         double d3 = this.blockPos.getZ() + 0.5;
         AutoSorterChest.submitItemRender(poseStack, this.itemStack, d - vec.x, d2 - vec.y, d3 - vec.z, 0.25F, this.blockPos.hashCode());
      }
   }
}
