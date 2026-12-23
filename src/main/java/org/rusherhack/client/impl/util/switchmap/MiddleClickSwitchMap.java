package org.rusherhack.client.impl.util.switchmap;

import net.minecraft.world.phys.HitResult.Type;

public final class MiddleClickSwitchMap {
   public static final int[] ints = new int[Type.values().length];

   static {
      try {
         ints[Type.ENTITY.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[Type.BLOCK.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }
   }
}
