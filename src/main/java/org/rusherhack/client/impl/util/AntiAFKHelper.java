package org.rusherhack.client.impl.util;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.pathing.goals.GoalXZ;
import java.util.Optional;
import org.rusherhack.client.api.Globals;

public final class AntiAFKHelper implements Globals {
   private static int cornerIndex = -1;
   private static boolean active = false;

   public static void resetCorner() {
      cornerIndex = -1;
   }

   public static void stepToNextCorner() {
      IBaritone baritone;
      IBaritone baritone2 = baritone = BaritoneAPI.getProvider().getPrimaryBaritone();
      Optional opt = baritone2.getPathingBehavior().ticksRemainingInSegment();
      if (baritone2.getCustomGoalProcess().isActive()) {
         if (opt.isEmpty() || (Double)opt.get() < 100.0 || active) {
            return;
         }

         cornerIndex++;
      } else {
         active = false;
      }

      int n;
      int n2;
      switch (cornerIndex) {
         case 0:
            n2 = Globals.mc.player.chunkPosition().x * 16 + 8;
            n = (Globals.mc.player.chunkPosition().z - 1) * 16 + 8;
            break;
         case 1:
            n2 = (Globals.mc.player.chunkPosition().x + 1) * 16 + 8;
            n = Globals.mc.player.chunkPosition().z * 16 + 8;
            break;
         case 2:
            n2 = Globals.mc.player.chunkPosition().x * 16 + 8;
            n = (Globals.mc.player.chunkPosition().z + 1) * 16 + 8;
            break;
         case 3:
            n2 = (Globals.mc.player.chunkPosition().x - 1) * 16 + 8;
            n = Globals.mc.player.chunkPosition().z * 16 + 8;
            break;
         default:
            n2 = Globals.mc.player.chunkPosition().x * 16 + 8;
            n = Globals.mc.player.chunkPosition().z * 16 + 8;
      }

      GoalXZ goalXZ = new GoalXZ(n2, n);
      baritone.getCustomGoalProcess().setGoalAndPath(goalXZ);
      cornerIndex++;
      if (cornerIndex > 3) {
         cornerIndex = 0;
      }
   }

   public static void onToggle() {
      cornerIndex = -1;
      active = BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().isActive();
   }
}
