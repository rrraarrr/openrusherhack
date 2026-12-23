package org.rusherhack.client.impl.util.enums;
import org.rusherhack.client.impl.util.AntiAFKHelper;
import org.rusherhack.client.impl.module.misc.AntiAFK;

import java.util.Random;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.InteractionHand;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;

public enum AntiAFKAction {
   JUMP(() -> {
      if (Globals.mc.player.onGround()) {
         Globals.mc.player.jumpFromGround();
      }
   }),
   SWING(() -> Globals.mc.player.swing(InteractionHand.MAIN_HAND)),
   ROTATE(() -> Globals.mc.player.setYRot(Globals.mc.player.getYRot() + (-180 + new Random().nextInt(360)))),
   SNEAK(() -> {
      KeyMapping keyMapping = Globals.mc.options.keyShift;
      boolean flag = !Globals.mc.options.keyShift.isDown();

      keyMapping.setDown(flag);
   }),
   MOVE(() -> {
      KeyMapping keyMapping2 = AntiAFK.keyMappingList.get(new Random().nextInt(AntiAFK.keyMappingList.size()));
      keyMapping2.setDown(true);
      AntiAFK.timer3.reset();
   }),
   STATS(() -> Globals.mc.player.connection.sendCommand("stats")),
   BARITONE(() -> {
      if (RusherHackClient.BARITONE_LOADED) {
         AntiAFKHelper.stepToNextCorner();
      }
   });

   public final Runnable action;
   private static final AntiAFKAction[] $VALUES = $values();

   private static AntiAFKAction[] $values() {
      AntiAFKAction[] antiAFKActions = new AntiAFKAction[]{JUMP, null, null, null, null, null, null};
      antiAFKActions[1] = SWING;
      antiAFKActions[2] = ROTATE;
      antiAFKActions[3] = SNEAK;
      antiAFKActions[4] = MOVE;
      antiAFKActions[5] = STATS;
      antiAFKActions[6] = BARITONE;
      return antiAFKActions;
   }

   static {
   }

   AntiAFKAction(Runnable task) {
      this.action = task;
   }
}
