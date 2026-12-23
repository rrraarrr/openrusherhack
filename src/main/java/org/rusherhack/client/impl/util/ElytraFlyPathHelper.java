package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.util.enums.ElytraFlightMode;
import org.rusherhack.client.impl.module.movement.ElytraFly;

import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.process.IBaritoneProcess;
import java.util.Optional;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.player.EventTravel;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class ElytraFlyPathHelper implements Globals {
   private boolean pathingStarted;
   public static final ElytraFlyPathHelper elytraFlyPathHelper = new ElytraFlyPathHelper();
   private float savedYaw;
   public boolean passingObstacle = false;
   private float savedPitch;

   @Subscribe
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (this.passingObstacle && !this.pathingStarted && (!Globals.mc.player.onGround() || Globals.mc.player.isFallFlying()) && ElytraFly.INSTANCE.timer4.passed(500.0)) {
         event.setPitch(ElytraFly.INSTANCE.pitch2.getValue());
      }
   }

   @Subscribe
   private void onMove(EventMove event) {
   }

   @Subscribe
   private void onTravel(EventTravel event) {
      if (this.passingObstacle && !this.pathingStarted && (!Globals.mc.player.onGround() || Globals.mc.player.isFallFlying()) && ElytraFly.INSTANCE.timer4.passed(500.0)) {
         event.setPitch(ElytraFly.INSTANCE.pitch2.getValue());
      }
   }

   public ElytraFlyPathHelper() {
      this.pathingStarted = false;
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (ElytraFly.INSTANCE != null && ElytraFly.INSTANCE.isToggled() && (Boolean)ElytraFly.INSTANCE.highwayObstaclePasser.getValue()) {
         ElytraFlightMode elytraFlightMode = ElytraFly.INSTANCE.mode2.getValue();
         float f = ElytraFly.INSTANCE.roundYaw.getValue() ? Math.round(Globals.mc.player.getYRot() / 45.0F) * 45 : Globals.mc.player.getYRot();
         ElytraFlyPathHelper elytraFlyPathHelper2;
         if (this.passingObstacle) {
            ElytraFly.INSTANCE.bounceActive = false;
            elytraFlyPathHelper2 = this;
         } else if (!PlayerUtils.getInput().hasHorizontalInput()) {
            elytraFlyPathHelper2 = this;
         } else {
            if (Globals.mc.player.isFallFlying() || elytraFlightMode.equals(ElytraFlightMode.OFF) || elytraFlightMode.equals(ElytraFlightMode.PACKET)) {
               double[] doubles = PlayerUtils.getDirectionalSpeed(Globals.mc.player, f, 3.0, 1.0F, 0.0F);
               double value = ElytraFly.INSTANCE.distance2.getValue();
               double value2 = ElytraFly.INSTANCE.width.getValue();
               double value3 = ElytraFly.INSTANCE.height.getValue();
               double d = doubles[0];
               Vec3 vec = new Vec3(d, 0.0, doubles[1]).normalize().scale(value);
               AABB box = new AABB(0.0, 0.0, 0.0, 0.0, value3, 0.0).inflate(value2 / 2.0, 0.0, value2 / 2.0).move(Globals.mc.player.position());
               boolean flag = false;
               double d2 = ElytraFly.INSTANCE.mode2.getValue().equals(ElytraFlightMode.BOUNCE) ? ElytraFly.INSTANCE.getDistanceToGround(false) : 0.0;
               double d3;
               if (d2 > 5.0) {
                  d2 = 0.0;
                  d3 = value2;
               } else {
                  if (d2 < 0.01) {
                     d2 = 0.0;
                  }

                  d3 = value2;
               }

               for (double d4 = -d3 / 2.0; d4 < value2 / 2.0; d4 += 0.1) {
                  double d5;
                  double d6 = d5 = 0.0;

                  while (d6 < value3) {
                     double d7;
                     double d8 = Math.cos(d7 = Math.toRadians(f + 90.0F));
                     double d9 = Math.sin(d7);
                     double d10 = d4 * d9;
                     double d11 = -d4 * d8;
                     Vec3 vec2;
                     Vec3 vec3 = vec2 = Globals.mc.player.position().add(d10, d5, d11).subtract(0.0, d2, 0.0);
                     Vec3 vec4;
                     double d12;
                     if (RaycastHelper.raycast(vec3, vec4 = vec3.add(vec), Block.COLLIDER, Fluid.NONE, Globals.mc.player).getType() != Type.MISS) {
                        flag = true;
                        d12 = d5;
                     } else {
                        EntityHitResult hit;
                        if ((Boolean)ElytraFly.INSTANCE.entities.getValue()
                           && (hit = ProjectileUtil.getEntityHitResult(Globals.mc.player, vec2, vec4, box.expandTowards(vec), Entity::isPushable, value))
                              != null
                           && !hit.getType().equals(Type.MISS)) {
                           flag = true;
                        }

                        d12 = d5;
                     }

                     d6 = d5 = d12 + 0.5;
                  }
               }

               if (flag) {
                  ChatUtils.print("Passing obstacle");
                  this.passingObstacle = true;
                  ElytraFly.INSTANCE.queueingPackets = false;
                  ElytraFly.INSTANCE.flushPacketQueue();
                  ElytraFly.INSTANCE.obstaclePasserRunning = true;
                  this.savedYaw = Globals.mc.player.getYRot();
                  this.savedPitch = Globals.mc.player.getXRot();
               }

               return;
            }

            elytraFlyPathHelper2 = this;
         }

         if (elytraFlyPathHelper2.passingObstacle) {
            ElytraFly.INSTANCE.flyTicks = 0;
            if (this.pathingStarted) {
               if (!BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().isActive()) {
                  this.passingObstacle = false;
                  ElytraFly.INSTANCE.obstaclePasserRunning = false;
                  ElytraFly.INSTANCE.rubberbandCooldown = 3;
                  this.pathingStarted = false;
                  BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().cancelEverything();
                  Globals.mc.player.setYRot(this.savedYaw);
                  Globals.mc.player.setXRot(this.savedPitch);
               }
            } else if ((!Globals.mc.player.onGround() || Globals.mc.player.isFallFlying()) && !elytraFlightMode.equals(ElytraFlightMode.OFF)) {
               if (Globals.mc.player.isFallFlying()) {
                  Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.START_FALL_FLYING));
               }
            } else {
               Vec3 vec5;
               Goal goal = GoalXZ.fromDirection(vec5 = Globals.mc.player.position(), f, ElytraFly.INSTANCE.distance.getValue());
               if ((Boolean)ElytraFly.INSTANCE.axisAlign.getValue()) {
                  GoalXZ goalXZ;
                  GoalXZ goalXZ2 = goalXZ = (GoalXZ)goal;
                  int n = Math.abs(goalXZ2.getX());
                  int n2 = Math.abs(goalXZ2.getZ());
                  boolean flag2 = n > 500 && n2 > 500 && Math.abs(n - n2) < 100;

                  if (flag2) {
                     boolean flag3 = goalXZ.getX() < 0;

                     boolean flag4 = goalXZ.getZ() < 0;

                     boolean flag5 = !(!(n < Math.abs(vec5.x)) && !(n2 < Math.abs(vec5.z)));

                     if (flag5 && n > n2 || !flag5 && n < n2) {
                        goal = new GoalXZ(flag3 ? -n : n, flag4 ? -n : n);
                     } else {
                        goal = new GoalXZ(flag3 ? -n2 : n2, flag4 ? -n2 : n2);
                     }
                  } else if (n <= 100) {
                     goal = new GoalXZ(0, goalXZ.getZ());
                  } else if (n2 <= 100) {
                     goal = new GoalXZ(goalXZ.getX(), 0);
                  }
               } else {
                  if ((Boolean)ElytraFly.INSTANCE.xAlign.getValue()) {
                     GoalXZ goalXZ3 = (GoalXZ)goal;
                     goal = new GoalXZ(ElytraFly.INSTANCE.coord2.getValue(), goalXZ3.getZ());
                  }

                  if ((Boolean)ElytraFly.INSTANCE.zAlign.getValue()) {
                     GoalXZ goalXZ4 = (GoalXZ)goal;
                     goal = new GoalXZ(goalXZ4.getX(), ElytraFly.INSTANCE.coord.getValue());
                  }
               }

               if ((Boolean)ElytraFly.INSTANCE.yAlign.getValue()) {
                  GoalXZ goalXZ5 = (GoalXZ)goal;
                  goal = new GoalBlock(goalXZ5.getX(), ElytraFly.INSTANCE.level.getValue(), goalXZ5.getZ());
               }

               Optional opt;
               if ((opt = BaritoneAPI.getProvider().getPrimaryBaritone().getPathingControlManager().mostRecentInControl()).isPresent()
                  && ((IBaritoneProcess)opt.get()).displayName().toLowerCase().contains("pause/resume")) {
                  BaritoneAPI.getProvider().getPrimaryBaritone().getCommandManager().execute("stop");
               }

               BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(goal);
               this.pathingStarted = true;
            }
         }
      } else {
         this.pathingStarted = this.passingObstacle = false;
         ElytraFly.INSTANCE.obstaclePasserRunning = false;
      }
   }

   public static void cancelObstaclePass() {
      if (ElytraFly.INSTANCE.obstaclePasserRunning) {
         BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(null);
         BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().cancelEverything();
      }

      elytraFlyPathHelper.passingObstacle = false;
   }
}
