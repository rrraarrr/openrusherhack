package org.rusherhack.client.impl.util.switchmap;

import net.minecraft.world.phys.HitResult.Type;

public final class PvpInfoSwitchMap {
   public static final int[] ints = new int[Type.values().length];

   static {
      try {
         ints[Type.MISS.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[Type.ENTITY.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         ints[Type.BLOCK.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }
   }
}
