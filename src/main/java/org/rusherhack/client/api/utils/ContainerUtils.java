package org.rusherhack.client.api.utils;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.api.Globals;

public final class ContainerUtils implements Globals {

   public static int getMenuSize(AbstractContainerMenu abstractContainerMenu) {
      if (abstractContainerMenu == null) {
         return 0;
      } else {
         return abstractContainerMenu instanceof InventoryMenu ? abstractContainerMenu.slots.size() : abstractContainerMenu.slots.size() - 36;
      }
   }

   public static void loopContainer(AbstractContainerMenu abstractContainerMenu, BiFunction<Integer, ItemStack, Boolean> biFunction) {

      for (int i = 0; i < getMenuSize(abstractContainerMenu); i++) {
         ItemStack stack = abstractContainerMenu.getSlot(i).getItem();
         if ((Boolean)biFunction.apply(i, stack)) {
            return;
         }
      }
   }

   @Nullable
   public static AbstractContainerMenu getContainerMenu() {
      return getContainerMenuFromScreen(Globals.mc.screen);
   }

   public static int findItem(AbstractContainerMenu abstractContainerMenu, Predicate<ItemStack> predicate, Comparator<ItemStack> comparator) {
      AtomicReference atomicReference = new AtomicReference();
      AtomicInteger atomicInteger = new AtomicInteger(-1);
      loopContainer(abstractContainerMenu, (a, b2) -> {
         ItemStack stack = b2;
         Predicate predicate2 = predicate;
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
      });
      return atomicInteger.get();
   }

   public static boolean isContainerEmpty(AbstractContainerMenu abstractContainerMenu) {
      AtomicBoolean atomicBoolean = new AtomicBoolean(true);
      loopContainer(abstractContainerMenu, (a, b2) -> {
         ItemStack stack = b2;
         if (!stack.isEmpty()) {
            atomicBoolean.set(false);
            return true;
         } else {
            return false;
         }
      });
      return atomicBoolean.get();
   }

   public static int findItem(AbstractContainerMenu abstractContainerMenu, Predicate<ItemStack> predicate) {
      Predicate predicate2 = predicate;
      return findItem(abstractContainerMenu, predicate2, null);
   }

   @Nullable
   public static AbstractContainerMenu getContainerMenuFromScreen(Screen screen) {
      if (Globals.mc.player == null || screen == null) {
         return null;
      } else if (screen instanceof AbstractContainerScreen abstractContainerScreen) {
         return !Globals.mc.player.hasContainerOpen() ? null : abstractContainerScreen.getMenu();
      } else {
         return null;
      }
   }

   public static boolean isContainerFull(AbstractContainerMenu abstractContainerMenu) {
      if (findItem(abstractContainerMenu, ItemStack::isEmpty) == -1) {
         return true;
      } else {
         return false;
      }
   }

   public static int findItem(AbstractContainerMenu abstractContainerMenu, Item item) {
      return findItem(abstractContainerMenu, a -> {
         ItemStack stack = a;
         return stack.is(item);
      }, null);
   }
}
