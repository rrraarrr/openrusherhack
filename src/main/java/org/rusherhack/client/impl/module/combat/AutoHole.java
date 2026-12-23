package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.module.movement.Speed;
import org.rusherhack.client.impl.module.player.Blink;
import org.rusherhack.client.impl.module.render.HoleESP;

import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.utils.BetterBlockPos;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.impl.events.game.EventPlayerDeath;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class AutoHole extends ToggleableModule {
   private final BooleanSetting blink = new BooleanSetting("Blink", true);
   private final BooleanSetting ignoreOwnHole = new BooleanSetting("IgnoreOwnHole", true);
   private final BooleanSetting ignoreDeep = new BooleanSetting("IgnoreDeep", true);
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 10.0F, 1.0F, 30.0F);

   @Subscribe
   private void onQuit(EventQuit event) {
      this.toggle();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      if (Blink.INSTANCE.isToggled()) {
         Blink.INSTANCE.toggle();
         if (BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().isActive()) {
            BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoal(null);
         }
      }

      Speed.paused = false;
   }

   @Subscribe
   private void onPlayerDeath(EventPlayerDeath event) {
      this.toggle();
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      BaritoneAPI.getSettings().allowBreak.value = false;
      if (!BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().isActive() && (Boolean)this.blink.getValue()) {
         Blink.INSTANCE.toggle();
         if (!Blink.INSTANCE.isToggled()) {
            this.toggle();
            return;
         }
      }

      if (BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().isActive()) {
         Speed.paused = true;
      } else {
         BetterBlockPos betterBlockPos;
         AutoHole autoHole;
         if ((betterBlockPos = this.findNearestHole()) != null) {
            BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalBlock(betterBlockPos));
            autoHole = this;
         } else {
            autoHole = this;
            this.sendNotification(NotificationType.ERROR, "Cannot find a hole");
         }

         if (!(Boolean)autoHole.blink.getValue()) {
            this.toggle();
         }
      }
   }

   private BetterBlockPos findNearestHole() {
      double d = 9999999.0;
      BetterBlockPos betterBlockPos = null;
      Iterator it = WorldUtils.getSphere(Globals.mc.player.blockPosition(), this.range.getValue()).iterator();

      label36:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            BlockPos pos = (BlockPos)it.next();
            double d2 = Globals.mc.player.position().distanceToSqr(pos.getCenter());
            if (!HoleESP.isSingleHole(pos) || !(d2 < d)) {
               continue label36;
            }

            if ((Boolean)this.ignoreOwnHole.getValue() && Globals.mc.player.position().distanceTo(pos.getCenter()) <= 1.0) {
               it2 = it;
            } else {
               if (!(Boolean)this.ignoreDeep.getValue() || !HoleESP.isRaisedHole(pos)) {
                  d = d2;
                  betterBlockPos = new BetterBlockPos(pos);
                  continue label36;
               }

               it2 = it;
            }
         }

         return betterBlockPos;
      }
   }

   public AutoHole() {
      super("AutoHole", "Automatically move to holes with baritone", ModuleCategory.COMBAT);
      this.setNotify(false);
      this.registerSettings(this.range, this.blink, this.ignoreOwnHole, this.ignoreDeep);
   }
}
