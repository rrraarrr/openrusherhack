package org.rusherhack.client.impl.util.switchmap;

import org.rusherhack.client.impl.events.game.PushType;

public final class VelocitySwitchMap {
   public static final int[] ints = new int[PushType.values().length];

   static {
      try {
         ints[PushType.ENTITY.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[PushType.BLOCK.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         ints[PushType.WATER.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }
   }
}
