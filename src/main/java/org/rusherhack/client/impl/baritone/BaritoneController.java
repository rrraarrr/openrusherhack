package org.rusherhack.client.impl.baritone;

import baritone.api.BaritoneAPI;
import baritone.api.pathing.calc.IPath;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.process.IBaritoneProcess;
import baritone.api.process.ICustomGoalProcess;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.internal.EventBaritoneControl;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.Setting;

public final class BaritoneController implements IBaritoneController {
   @Override
   public void setAssumeStep(boolean flag) {
      BaritoneAPI.getSettings().assumeStep.value = flag;
   }

   @Override
   public void setAssumeExternalAutoTool(boolean flag) {
      BaritoneAPI.getSettings().assumeExternalAutoTool.value = flag;
   }

   @Override
   public void setAssumeWalkOnLiquid(boolean flag) {
      BaritoneAPI.getSettings().assumeWalkOnWater.value = flag;
      BaritoneAPI.getSettings().assumeWalkOnLava.value = flag;
   }

   @Override
   public void pathTo(double d, double d2, double d3) {
      GoalBlock goalBlock = new GoalBlock((int)d, (int)d2, (int)d3);
      BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(goalBlock);
   }

   public static String getStatusInfo() {
      StringBuilder sb = new StringBuilder();
      Optional opt = BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().getPath();
      StringBuilder sb2 = sb.append("Pathing: ");
      boolean flag = opt.isPresent() && BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().isPathing();

      sb2.append(flag);
      if (opt.isPresent()) {
         sb.append(" PRESENT: ").append(((IPath)opt.get()).getDest().toString());
      }

      Optional opt2;
      if ((opt2 = BaritoneAPI.getProvider().getPrimaryBaritone().getPathingControlManager().mostRecentInControl()).isPresent()) {
         sb.append("\nPROCESS: ").append(((IBaritoneProcess)opt2.get()).displayName());
      }

      return sb.toString();
   }

   @Override
   public void pathTo(BlockPos pos) {
      GoalBlock goalBlock = new GoalBlock(pos);
      BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(goalBlock);
   }

   public BaritoneController() {
      BaritoneAPI.getProvider().getPrimaryBaritone().getPathingControlManager().registerProcess(new BaritoneCustomProcess());
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      EventBaritoneControl event2 = new EventBaritoneControl();
      RusherHackClient.eventBus.post(event2);
      BaritoneCustomProcess.active = event2.isCancelled();
      if (event2.isCancelled()) {
         BaritoneCustomProcess.active = true;
      }
   }

   @Override
   public void executeBaritoneCommand(String str) {
      BaritoneAPI.getProvider().getPrimaryBaritone().getCommandManager().execute(str);
   }

   @Override
   public boolean isPathing() {
      if (BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().isPathing()) {
         return true;
      } else {
         Optional opt;
         if ((opt = BaritoneAPI.getProvider().getPrimaryBaritone().getPathingControlManager().mostRecentInControl()).isEmpty()) {
            return false;
         } else {
            IBaritoneProcess baritoneProcess;
            if ((baritoneProcess = (IBaritoneProcess)opt.get()) instanceof ICustomGoalProcess && ((ICustomGoalProcess)baritoneProcess).getGoal() != null) {
               return false;
            } else {
               return baritoneProcess.displayName().toLowerCase().contains("pause") ? false : baritoneProcess.isActive();
            }
         }
      }
   }
}
