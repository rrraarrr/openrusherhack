package org.rusherhack.client.impl.render;

import net.minecraft.util.Util.OS;

public final class FontAtlasBuilder {
   public static final int[] ints = new int[OS.values().length];

   static {
      try {
         ints[OS.WINDOWS.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[OS.LINUX.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         ints[OS.OSX.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }
   }
}
