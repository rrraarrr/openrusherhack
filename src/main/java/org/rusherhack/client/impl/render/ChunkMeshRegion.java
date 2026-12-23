package org.rusherhack.client.impl.render;

import net.minecraft.core.Direction;

public final class ChunkMeshRegion {
   public static final int[] ints = new int[Direction.values().length];

   static {
      try {
         ints[Direction.UP.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[Direction.DOWN.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         ints[Direction.NORTH.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }

      try {
         ints[Direction.SOUTH.ordinal()] = 4;
      } catch (NoSuchFieldError e4) {
      }

      try {
         ints[Direction.WEST.ordinal()] = 5;
      } catch (NoSuchFieldError e5) {
      }

      try {
         ints[Direction.EAST.ordinal()] = 6;
      } catch (NoSuchFieldError e6) {
      }
   }
}
