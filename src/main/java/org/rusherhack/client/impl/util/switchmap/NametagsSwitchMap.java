package org.rusherhack.client.impl.util.switchmap;

import net.minecraft.world.level.GameType;

public final class NametagsSwitchMap {
   public static final int[] ints = new int[GameType.values().length];

   static {
      try {
         ints[GameType.SURVIVAL.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[GameType.CREATIVE.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         ints[GameType.ADVENTURE.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }

      try {
         ints[GameType.SPECTATOR.ordinal()] = 4;
      } catch (NoSuchFieldError e4) {
      }
   }
}
