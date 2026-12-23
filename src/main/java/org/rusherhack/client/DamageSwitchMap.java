package org.rusherhack.client;

import net.minecraft.world.Difficulty;

public final class DamageSwitchMap {
   public static final int[] ints = new int[Difficulty.values().length];

   static {
      try {
         ints[Difficulty.EASY.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[Difficulty.NORMAL.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         ints[Difficulty.PEACEFUL.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }

      try {
         ints[Difficulty.HARD.ordinal()] = 4;
      } catch (NoSuchFieldError e4) {
      }
   }
}
