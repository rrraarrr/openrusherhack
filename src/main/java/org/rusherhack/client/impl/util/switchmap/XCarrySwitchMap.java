package org.rusherhack.client.impl.util.switchmap;

import net.minecraft.world.inventory.ClickType;

public final class XCarrySwitchMap {
   public static final int[] ints = new int[ClickType.values().length];

   static {
      try {
         ints[ClickType.QUICK_MOVE.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[ClickType.PICKUP.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         ints[ClickType.SWAP.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }
   }
}
