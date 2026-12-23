package org.rusherhack.client.impl.util.switchmap;

import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;

public final class ScaffoldSwitchMap {
   public static final int[] ints = new int[AxisDirection.values().length];
   public static final int[] ints2;
   public static final int[] ints3;

   static {
      try {
         ints[AxisDirection.POSITIVE.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[AxisDirection.NEGATIVE.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      ints3 = new int[Axis.values().length];

      try {
         ints3[Axis.Z.ordinal()] = 1;
      } catch (NoSuchFieldError e3) {
      }

      try {
         ints3[Axis.X.ordinal()] = 2;
      } catch (NoSuchFieldError e4) {
      }

      ints2 = new int[Direction.values().length];

      try {
         ints2[Direction.WEST.ordinal()] = 1;
      } catch (NoSuchFieldError e5) {
      }

      try {
         ints2[Direction.EAST.ordinal()] = 2;
      } catch (NoSuchFieldError e6) {
      }

      try {
         ints2[Direction.NORTH.ordinal()] = 3;
      } catch (NoSuchFieldError e7) {
      }

      try {
         ints2[Direction.SOUTH.ordinal()] = 4;
      } catch (NoSuchFieldError e8) {
      }
   }
}
