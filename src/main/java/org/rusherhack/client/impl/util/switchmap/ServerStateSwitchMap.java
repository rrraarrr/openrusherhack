package org.rusherhack.client.impl.util.switchmap;

import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.InteractionHand;

public final class ServerStateSwitchMap {
   public static final int[] ints;
   public static final int[] ints2 = new int[InteractionHand.values().length];

   static {
      try {
         ints2[InteractionHand.MAIN_HAND.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints2[InteractionHand.OFF_HAND.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      ints = new int[Action.values().length];

      try {
         ints[Action.START_SPRINTING.ordinal()] = 1;
      } catch (NoSuchFieldError e3) {
      }

      try {
         ints[Action.STOP_SPRINTING.ordinal()] = 2;
      } catch (NoSuchFieldError e4) {
      }
   }
}
