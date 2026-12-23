package org.rusherhack.client.impl.util.switchmap;

import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import org.rusherhack.core.event.stage.Stage;

public final class FastBreakSwitchMap {
   public static final int[] ints;
   public static final int[] ints2 = new int[Action.values().length];

   static {
      try {
         ints2[Action.START_DESTROY_BLOCK.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints2[Action.STOP_DESTROY_BLOCK.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         ints2[Action.ABORT_DESTROY_BLOCK.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }

      ints = new int[Stage.values().length];

      try {
         ints[Stage.PRE.ordinal()] = 1;
      } catch (NoSuchFieldError e4) {
      }

      try {
         ints[Stage.ON.ordinal()] = 2;
      } catch (NoSuchFieldError e5) {
      }

      try {
         ints[Stage.POST.ordinal()] = 3;
      } catch (NoSuchFieldError e6) {
      }
   }
}
