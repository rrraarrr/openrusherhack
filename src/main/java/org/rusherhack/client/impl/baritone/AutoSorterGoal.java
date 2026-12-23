package org.rusherhack.client.impl.baritone;

import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.RotationUtils;
import net.minecraft.core.BlockPos;

public final class AutoSorterGoal extends GoalBlock {
   private final IPlayerContext playerContext;

   @Override
   public double heuristic(int n, int n2, int n3) {
      int n4 = n - super.x;
      n4 = n2 - super.y;
      n4 = n3 - super.z;
      return super.y * 100 + super.heuristic(n, n2, n3);
   }

   @Override
   public boolean isInGoal(int n, int n2, int n3) {
      BlockPos pos = this.getGoalPos();
      if (RotationUtils.reachable(BaritoneAPI.getProvider().getPrimaryBaritone().getPlayerContext(), pos).isPresent()) {
         return true;
      }

      int n4 = n - this.x;
      int n5 = n2 - this.y;
      int n6 = n3 - this.z;
      int n7 = Math.abs(n4) + Math.abs(n6);
      int n8;
      if (n5 < 0) {
         n8 = n5 + 1;
      } else {
         n8 = n5;
      }

      int n9 = Math.abs(n8);
      if (n7 <= 1 && n9 <= 3) {
         return true;
      } else {
         return false;
      }
   }

   public AutoSorterGoal(BlockPos pos, IPlayerContext playerContext2) {
      super(pos);
      this.playerContext = playerContext2;
   }
}
