package org.rusherhack.mixin.util;

import net.minecraft.client.gui.Font.DisplayMode;

public final class MissingGlyphProvider {
   public static final int[] ints = new int[DisplayMode.values().length];

   static {
      try {
         ints[DisplayMode.NORMAL.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[DisplayMode.SEE_THROUGH.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         ints[DisplayMode.POLYGON_OFFSET.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }
   }
}
