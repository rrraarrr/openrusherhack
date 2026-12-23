package org.rusherhack.client.impl.util.switchmap;

import net.minecraft.world.InteractionHand;

public final class NoSlowSwitchMap {
   public static final int[] ints = new int[InteractionHand.values().length];

   static {
      try {
         ints[InteractionHand.MAIN_HAND.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[InteractionHand.OFF_HAND.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }
   }
}
