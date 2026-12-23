package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.module.movement.ElytraFly;

import java.util.concurrent.TimeUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.objects.PlayerInput;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.MathUtils;

public final class ElytraFlyHelper {
   private long lastResetTime;
   private int climbTicks;
   private float currentPitch;
   private int boostTickCount;
   private int gainTicks;
   private float targetPitch;
   private boolean gainingSpeed;
   public final ElytraFly elytraFly;

   public void update(LocalPlayer player) {
      PlayerInput text = PlayerUtils.getInput();
      Vec3 vec;
      double d = Math.sqrt((vec = player.getDeltaMovement()).x * vec.x + vec.z * vec.z);
      float f = (float)Math.toRadians(player.getYRot());
      float f2 = (float)(-4.1 - (2.0 - this.elytraFly.speedLimit2.getValue() / 20.0 / 3.6) * 2.5);
      boolean flag = (Boolean)this.elytraFly.updatedNCP.getValue() && System.currentTimeMillis() - this.lastResetTime <= TimeUnit.SECONDS.toMillis(3L);

      boolean flag2 = !(Boolean)this.elytraFly.updatedNCP.getValue() && !this.elytraFly.timer4.passed(TimeUnit.SECONDS.toMillis(5L));

      boolean flag3 = !(!(d * 20.0 * 3.6 >= this.elytraFly.emergeSpeed.getValue().floatValue()) && !(this.elytraFly.getDistanceToGround(false) < 4.0));

      ElytraFlyHelper elytraFlyHelper;
      if (player.getY() <= this.elytraFly.targetY.getValue().intValue() && flag3 && !flag2) {
         this.elytraFly.debug("begin ascend");
         this.targetPitch = this.elytraFly.numberSetting2.getValue();
         elytraFlyHelper = this;
         this.gainingSpeed = false;
         this.boostTickCount = 0;
      } else {
         if (player.getY() >= this.elytraFly.maximumY.getValue().intValue() && !flag2) {
            this.elytraFly.debug("max y reached");
            this.targetPitch = vec.y > 1.0 ? 40.0F : f2;
            boolean flag4 = vec.y > 1.0;

            this.gainingSpeed = flag4;
            this.boostTickCount = 0;
         }

         elytraFlyHelper = this;
      }

      boolean flag5 = !(!(elytraFlyHelper.targetPitch >= f2) || flag3 || (Boolean)this.elytraFly.stabilize.getValue() && !(player.getY() <= this.elytraFly.targetY.getValue().intValue()));

      if (this.targetPitch == -40.0F) {
      }

      if (!this.gainingSpeed && (d <= (this.elytraFly.constant.getValue() ? 0.8 : 0.3) || flag5) && vec.y <= (this.elytraFly.constant.getValue() ? 1.1 : 0.1) && !flag2) {
         this.elytraFly.debug("start gaining");
         this.gainingSpeed = true;
         this.targetPitch = flag ? 20.0F : this.elytraFly.numberSetting.getValue();
         this.boostTickCount = 0;
      }

      ElytraFlyHelper elytraFlyHelper2;
      if (this.gainingSpeed) {
         this.gainTicks++;
         elytraFlyHelper2 = this;
         this.climbTicks = 0;
      } else {
         this.climbTicks++;
         elytraFlyHelper2 = this;
         this.gainTicks = 0;
      }

      if ((elytraFlyHelper2.gainingSpeed || (Boolean)this.elytraFly.constant.getValue()) && this.boostTickCount < this.elytraFly.boostTicks.getValue() && !flag2) {
         double d2 = this.elytraFly.applyAcceleration(text, this.elytraFly.speed3.getValue()) / (flag ? 11 : 20);
         double d3 = Math.sin(f) * d2;
         double d4 = Math.cos(f) * d2;
         Vec3 vec2 = vec.add(-d3, 0.0, d4);
         if ((Boolean)this.elytraFly.updatedNCP.getValue()) {
            if (Math.abs(vec2.x * 20.0) * 3.6 > this.elytraFly.speedLimit2.getValue()) {
               vec2 = vec2.multiply(0.9, 1.0, 1.0);
            }

            if (Math.abs(vec2.z * 20.0) * 3.6 > this.elytraFly.speedLimit2.getValue()) {
               vec2 = vec2.multiply(1.0, 1.0, 0.9);
            }
         }

         if ((Boolean)this.elytraFly.updatedNCP.getValue()
            || Math.abs(vec2.x * 20.0) * 3.6 <= this.elytraFly.speedLimit2.getValue() && Math.abs(vec2.z * 20.0) * 3.6 <= this.elytraFly.speedLimit2.getValue()) {
            player.setDeltaMovement(vec2);
            this.boostTickCount++;
         }
      }

      this.currentPitch = (float)MathUtils.interpolate(this.targetPitch, this.currentPitch, this.gainingSpeed ? 0.1 : 0.2);
      this.boostTickCount++;
   }

   public ElytraFlyHelper(ElytraFly elytraFly2) {
      this.elytraFly = elytraFly2;
      this.gainingSpeed = false;
      this.gainTicks = 0;
      this.climbTicks = 0;
      this.boostTickCount = 0;
      this.currentPitch = 0.0F;
      this.targetPitch = 0.0F;
      this.lastResetTime = System.currentTimeMillis();
   }

   public void reset(boolean flag) {
      this.gainingSpeed = false;
      this.gainTicks = this.climbTicks = this.boostTickCount = 0;
      this.currentPitch = this.targetPitch = 0.0F;
      this.lastResetTime = System.currentTimeMillis();
   }

   public float getCurrentPitch() {
      return this.currentPitch;
   }
}
