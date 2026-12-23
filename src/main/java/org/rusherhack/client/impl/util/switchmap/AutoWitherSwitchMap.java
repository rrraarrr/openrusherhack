package org.rusherhack.client.impl.util.switchmap;

import net.minecraft.core.Direction;

public final class AutoWitherSwitchMap {
   public static final int[] ints = new int[Direction.values().length];

   static {
      try {
         ints[Direction.SOUTH.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[Direction.WEST.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         ints[Direction.EAST.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }
   }
}
