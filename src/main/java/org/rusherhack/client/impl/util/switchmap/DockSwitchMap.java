package org.rusherhack.client.impl.util.switchmap;
import org.rusherhack.client.impl.util.enums.DockSide;

public final class DockSwitchMap {
   public static final int[] ints = new int[DockSide.values().length];

   static {
      try {
         ints[DockSide.LEFT.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[DockSide.RIGHT.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }
   }
}
