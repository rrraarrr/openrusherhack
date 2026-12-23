package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.baritone.BaritonePathHelper;

import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.GoalStrictDirection;
import org.rusherhack.client.api.Globals;

public final class AutoTunnelHelper {
   private static int lastHeight = 0;
   private static int lastWidth = 0;

   public static void resetState() {
      lastHeight = 0;
      lastWidth = 0;
   }

   public static void clearGoal() {
      BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoal(null);
   }

   public static void startTunnel(int n, int n2) {
      if (n == 2) {
         if (n2 == 1) {
            if (BaritonePathHelper.baritoneController.isPathing()) {
               if (lastWidth == 1 && lastHeight == 2) {
                  return;
               }
            }

            GoalStrictDirection goalStrictDirection = new GoalStrictDirection(Globals.mc.player.blockPosition(), Globals.mc.player.getDirection());
            BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(goalStrictDirection);
            lastHeight = 2;
            lastWidth = 1;
            return;
         }
      }

      if (!BaritoneAPI.getProvider().getPrimaryBaritone().getBuilderProcess().isActive() || n2 != lastWidth || n != lastHeight) {
         BaritoneAPI.getProvider().getPrimaryBaritone().getCommandManager().execute("tunnel " + n + " " + n2 + " 100");
         lastHeight = n;
         lastWidth = n2;
      }
   }
}
