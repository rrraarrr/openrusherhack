package org.rusherhack.client.impl.util.switchmap;

import org.rusherhack.core.event.stage.Stage;

public final class FreecamSwitchMap {
   public static final int[] ints = new int[Stage.values().length];

   static {
      try {
         ints[Stage.PRE.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[Stage.ON.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         ints[Stage.POST.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }
   }
}
