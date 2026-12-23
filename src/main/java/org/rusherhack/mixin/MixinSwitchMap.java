package org.rusherhack.mixin;

import org.rusherhack.client.api.utils.objects.Dimension;
import org.rusherhack.client.impl.util.enums.ReachMode;
import org.rusherhack.core.event.stage.Stage;

public final class MixinSwitchMap {
   public static final int[] ints;
   public static final int[] ints2;
   public static final int[] reachModeInts = new int[ReachMode.values().length];

   static {
      try {
         reachModeInts[ReachMode.NORMAL.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         reachModeInts[ReachMode.INFINITE.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      ints = new int[Dimension.values().length];

      try {
         ints[Dimension.OVERWORLD.ordinal()] = 1;
      } catch (NoSuchFieldError e3) {
      }

      try {
         ints[Dimension.NETHER.ordinal()] = 2;
      } catch (NoSuchFieldError e4) {
      }

      try {
         ints[Dimension.END.ordinal()] = 3;
      } catch (NoSuchFieldError e5) {
      }

      ints2 = new int[Stage.values().length];

      try {
         ints2[Stage.PRE.ordinal()] = 1;
      } catch (NoSuchFieldError e6) {
      }

      try {
         ints2[Stage.POST.ordinal()] = 2;
      } catch (NoSuchFieldError e7) {
      }
   }
}
