package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.module.movement.Speed;
import org.rusherhack.client.impl.module.render.HoleESP;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.MathUtils;

public final class Anchor extends ToggleableModule {
   private int delayTicks;
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 0.2F, 0.1F, 0.25F);
   private final BooleanSetting descend = new BooleanSetting("Descend", false);
   private final BooleanSetting pitchControl = new BooleanSetting("PitchControl", "Only descend while looking at set pitch", false);
   private final BooleanSetting autoDisable = new BooleanSetting("AutoDisable", false);
   private final NumberSetting<Integer> height;
   private final BooleanSetting doubles = new BooleanSetting("Doubles", "Descend into double holes", false);
   private final BooleanSetting center = new BooleanSetting("Center", true);
   private final NumberSetting<Float> speedSetting = new NumberSetting<>("Speed", 0.1F, 0.1F, 1.0F);
   private final BooleanSetting rayTrace = new BooleanSetting("RayTrace", true);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 30, 0, 60);
   private final NumberSetting<Integer> range = new NumberSetting<>("Range", 0, 0, 3);
   private final NumberSetting<Integer> pitch = new NumberSetting<>("Pitch", 45, -90, 90);

   @Subscribe(priority = -69)
   private void onMove(EventMove event) {
      BlockPos pos = Globals.mc.player.blockPosition();
      if (this.isTargetHole(pos) && Globals.mc.player.onGround()) {
         this.delayTicks = this.delay.getValue();
      }

      if (!(Boolean)this.pitchControl.getValue() || !(Globals.mc.player.getXRot() < this.pitch.getValue().intValue())) {
         if (this.delayTicks > 0) {
            this.delayTicks--;
         }

         BlockPos pos2 = null;
         double d = 9999.0;
         BlockPos pos3;
         if (this.isTargetHole(pos)) {
            pos3 = pos2 = pos;
         } else {
            int n;
            int n2;
            for (n = 1; n <= this.height.getValue(); n++) {
               int n3;
               for (n2 = -this.range.getValue(); n2 <= this.range.getValue(); n2++) {
                  for (n3 = -this.range.getValue(); n3 <= this.range.getValue(); n3++) {
                     BlockPos pos4;
                     double d2;
                     if ((d2 = RotationHelper.distanceToPlayer((pos4 = pos.offset(-n2, -n, -n3)).above(n))) < d
                        && this.isTargetHole(pos4)
                        && (!(Boolean)this.rayTrace.getValue() || this.canSeeHole(Globals.mc.player, pos4))) {
                        pos2 = pos4;
                        d = d2;
                     }
                  }
               }
            }

            pos3 = pos2;
         }

         if (pos3 != null) {
            BlockPos pos5 = null;
            boolean flag = (Boolean)this.doubles.getValue() && (pos5 = HoleESP.getDoubleHolePair(pos2)) != null;

            AABB box = new AABB(pos2);
            if (flag) {
               box = box.intersect(new AABB(pos5));
            }

            Vec3 vec = box.getCenter();
            double d3 = Globals.mc.player.getX() - vec.x;
            double d4 = Globals.mc.player.getZ() - vec.z;
            boolean flag2 = Math.abs(d3) < 0.2 && Math.abs(d4) < 0.2;

            if ((Boolean)this.center.getValue() && !flag2 && this.delayTicks <= 0) {
               double d5 = this.speed.getValue().floatValue();
               event.setX(MathUtils.clamp(-d3, -d5, d5));
               event.setZ(MathUtils.clamp(-d4, -d5, d5));
               return;
            }

            if (flag2) {
               if (this.delayTicks <= 0) {
                  if ((Boolean)this.descend.getValue()) {
                     event.setY(event.getY() - this.speedSetting.getValue().floatValue());
                  }

                  event.setX(0.0);
                  event.setZ(0.0);
               }

               if (Globals.mc.player.onGround() && (Boolean)this.autoDisable.getValue()) {
                  this.toggle();
               }
            }
         }
      }
   }

   private boolean canSeeHole(Entity entity, BlockPos pos) {
      if (Globals.mc.level.clip(new ClipContext(Globals.mc.player.position(), Vec3.atCenterOf(pos), Block.COLLIDER, Fluid.NONE, entity)).getType() == Type.MISS) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void onEnable() {
      this.delayTicks = 0;
   }

   public Anchor() {
      super("Anchor", "Stops your movement when you are over a hole", ModuleCategory.COMBAT);
      Integer n = 2;
      this.height = new NumberSetting<>("Height", n, 1, 5);
      this.delayTicks = 0;
      this.center.addSubSettings(this.range, this.rayTrace, this.speed);
      this.descend.addSubSettings(new Setting[]{this.speedSetting});
      this.pitchControl.addSubSettings(new Setting[]{this.pitch});
      this.registerSettings(this.height, this.center, this.descend, this.doubles, this.autoDisable, this.pitchControl, this.delay);
   }

   private boolean isTargetHole(BlockPos pos) {
      if (!HoleESP.isSingleHole(pos) && (!(Boolean)this.doubles.getValue() || !HoleESP.isDoubleHole(pos))) {
         return false;
      }

      return true;
   }
}
