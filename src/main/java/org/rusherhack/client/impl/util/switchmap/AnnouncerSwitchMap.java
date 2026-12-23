package org.rusherhack.client.impl.util.switchmap;

import net.minecraft.world.item.ItemUseAnimation;

public final class AnnouncerSwitchMap {
   public static final int[] ints = new int[ItemUseAnimation.values().length];

   static {
      try {
         ints[ItemUseAnimation.EAT.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[ItemUseAnimation.DRINK.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }
   }
}
