package org.rusherhack.client.api.utils;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.client.api.Globals;

public final class InventoryUtils implements Globals {
   public static int findItem(Predicate<ItemStack> predicate, Comparator<ItemStack> comparator, boolean flag, boolean flag2) {
      Predicate predicate2 = predicate;
      if (predicate2.test(Globals.mc.player.getMainHandItem())) {
         return getSelectedHotbarSlot() + 36;
      }

      if (flag2 && predicate2.test(Globals.mc.player.getOffhandItem())) {
         return 45;
      }

      AtomicReference atomicReference = new AtomicReference();
      AtomicInteger atomicInteger = new AtomicInteger(-1);
      BiFunction<Integer, ItemStack, Boolean> biFunction = (a, b) -> {
         ItemStack stack = b;
         if (predicate2.test(stack)) {
            if (comparator == null) {
               atomicInteger.set(a);
               return true;
            }

            if (atomicInteger.get() == -1 || comparator.compare(stack, (ItemStack)atomicReference.get()) > 0) {
               atomicReference.set(stack);
               atomicInteger.set(a);
            }
         }

         return false;
      };
      loopInventory(biFunction, true, false, true, flag);
      return atomicInteger.get();
   }

   public static void swapSlots(int n, int n2) {
      if (Globals.mc.player != null && Globals.mc.gameMode != null) {
         Globals.mc.gameMode.handleInventoryMouseClick(Globals.mc.player.containerMenu.containerId, n, n2, ClickType.SWAP, Globals.mc.player);
         Globals.mc.gameMode.tick();
      }
   }

   public static EquipmentSlot getEquipmentSlot(int n) {
      switch (n) {
         case 5:
            return EquipmentSlot.HEAD;
         case 6:
            return EquipmentSlot.CHEST;
         case 7:
            return EquipmentSlot.LEGS;
         case 8:
            return EquipmentSlot.FEET;
         case 45:
            return EquipmentSlot.OFFHAND;
         default:
            return EquipmentSlot.MAINHAND;
      }
   }

   public static boolean isInventoryFull() {
      if (findItem(ItemStack::isEmpty, false, false) == -1) {
         return true;
      } else {
         return false;
      }
   }

   public static int findItemHotbar(Item item) {
      return findItemHotbar(a -> {
         ItemStack stack = a;
         return stack.getItem().equals(item);
      });
   }

   public static void loopInventory(BiFunction<Integer, ItemStack, Boolean> biFunction, boolean flag, boolean flag2, boolean flag3, boolean flag4) {
      BiFunction biFunction2 = biFunction;
      int n = flag ? 9 : 36;
      int n2 = !flag2 ? 45 : 46;
      int n3;
      if (flag4) {
         n3 = n2 - 1;
      } else {
         n3 = n;
      }

      int n4 = n3;
      boolean flag5 = flag4;

      while (true) {
         if (flag5) {
            if (n4 < n) {
               break;
            }

            flag5 = flag3;
         } else {
            if (n4 >= n2) {
               break;
            }

            flag5 = flag3;
         }

         if (!flag5 && n4 >= 36 && n4 <= 44) {
            flag5 = false;
         } else {
            ItemStack stack = Globals.mc.player.inventoryMenu.getSlot(n4).getItem();
            if ((Boolean)biFunction2.apply(n4, stack)) {
               return;
            }
         }

         n4 += flag4 ? -1 : 1;
         flag5 = flag4;
      }
   }

   public static int findItemHotbar(Predicate<ItemStack> predicate, Comparator<ItemStack> comparator) {
      Predicate predicate2 = predicate;
      if (predicate2.test(Globals.mc.player.getMainHandItem())) {
         return getSelectedHotbarSlot();
      }

      AtomicReference atomicReference = new AtomicReference();
      AtomicInteger atomicInteger = new AtomicInteger(-1);
      BiFunction<Integer, ItemStack, Boolean> biFunction = (a, b) -> {
         ItemStack stack = b;
         if (predicate2.test(stack)) {
            if (comparator == null) {
               atomicInteger.set(a - 36);
               return true;
            }

            if (atomicInteger.get() == -1 || comparator.compare(stack, (ItemStack)atomicReference.get()) > 0) {
               atomicReference.set(stack);
               atomicInteger.set(a - 36);
            }
         }

         return false;
      };
      loopInventory(biFunction, false, false, true, false);
      return atomicInteger.get();
   }

   public static int getItemCount(Item item, boolean flag, boolean flag2) {
      return getItemCount(a -> {
         ItemStack stack = a;
         return stack.getItem().equals(item);
      }, flag, flag2);
   }

   public static void clickSlot(int n, boolean flag) {
      if (Globals.mc.player != null && Globals.mc.gameMode != null) {
         Globals.mc
            .gameMode
            .handleInventoryMouseClick(Globals.mc.player.containerMenu.containerId, n, 0, flag ? ClickType.QUICK_MOVE : ClickType.PICKUP, Globals.mc.player);
         Globals.mc.gameMode.tick();
      }
   }

   public static boolean isInventoryEmpty() {
      AtomicBoolean atomicBoolean = new AtomicBoolean(true);
      BiFunction<Integer, ItemStack, Boolean> biFunction = (a, b) -> {
         ItemStack stack = b;
         if (!stack.isEmpty()) {
            atomicBoolean.set(false);
            return true;
         } else {
            return false;
         }
      };
      loopInventory(biFunction, true, false, true, false);
      return atomicBoolean.get();
   }

   public static int findItemHotbar(Predicate<ItemStack> predicate) {
      return findItemHotbar(predicate, null);
   }

   public static int findItem(Item item, boolean flag, boolean flag2) {
      return findItem(a -> {
         ItemStack stack = a;
         return stack.is(item);
      }, flag, flag2);
   }

   public static int getItemCount(Predicate<ItemStack> predicate, boolean flag, boolean flag2) {
      Predicate predicate2 = predicate;
      AtomicInteger atomicInteger = new AtomicInteger(0);
      BiFunction<Integer, ItemStack, Boolean> biFunction = (a, b) -> {
         ItemStack stack = b;
         if (predicate2.test(stack)) {
            atomicInteger.addAndGet(stack.getCount());
         }

         return false;
      };
      boolean flag3;
      boolean flag4;
      if (!flag) {
         flag3 = true;
         flag4 = flag2;
      } else {
         flag3 = false;
         flag4 = flag2;
      }

      loopInventory(biFunction, flag3, flag4, true, false);
      return atomicInteger.get();
   }

   public static int getSelectedHotbarSlot() {
      return Globals.mc.player.getInventory().getSelectedSlot();
   }

   public static int getStackCount(Predicate<ItemStack> predicate, boolean flag, boolean flag2) {
      Predicate predicate2 = predicate;
      AtomicInteger atomicInteger = new AtomicInteger(0);
      BiFunction<Integer, ItemStack, Boolean> biFunction = (a, b) -> {
         ItemStack stack = b;
         if (predicate2.test(stack)) {
            atomicInteger.incrementAndGet();
         }

         return false;
      };
      boolean flag3;
      boolean flag4;
      if (!flag) {
         flag3 = true;
         flag4 = flag2;
      } else {
         flag3 = false;
         flag4 = flag2;
      }

      loopInventory(biFunction, flag3, flag4, true, false);
      return atomicInteger.get();
   }

   public static void setHotbarSlot(int n) {
      Globals.mc.player.getInventory().setSelectedSlot(n);
   }

   public static int findItem(Predicate<ItemStack> predicate, boolean flag, boolean flag2) {
      Predicate predicate2 = predicate;
      return findItem(predicate2, null, flag, flag2);
   }

   public static int hotbarToInvSlot(int n) {
      if (n == 40) {
         return 45;
      }

      if (Inventory.isHotbarSlot(n)) {
         return n + 36;
      }

      switch (n) {
         case 36:
            return 8;
         case 37:
            return 7;
         case 38:
            return 6;
         case 39:
            return 5;
         default:
            return n;
      }
   }

   public static int getInventorySlot(EquipmentSlot equipmentSlot) {
      switch (InventoryUtils$1.$SwitchMap$net$minecraft$world$entity$EquipmentSlot[equipmentSlot.ordinal()]) {
         case 1:
            return getSelectedHotbarSlot() + 36;
         case 2:
            return 45;
         case 3:
            return 5;
         case 4:
            return 6;
         case 5:
            return 7;
         case 6:
            return 8;
         default:
            return -1;
      }
   }

   public static int invToHotbarSlot(int n) {
      if (n == 45) {
         return 40;
      }

      if (InventoryMenu.isHotbarSlot(n)) {
         return n % 9;
      }

      switch (n) {
         case 5:
            return 39;
         case 6:
            return 38;
         case 7:
            return 37;
         case 8:
            return 36;
         default:
            return n;
      }
   }
}
