package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import java.util.Iterator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.MotionPredictor;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.system.IRotationManager;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.RotationUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class BowAimbot extends ToggleableModule {
   public static BowAimbot INSTANCE;
   private final CollapsibleSettingGroup collapsibleSettingGroup;
   private final NumberSetting<Integer> extrapolation = new NumberSetting<>("Extrapolation", "How many ticks in the future to extrapolate", 0, 0, 20);
   private LivingEntity livingEntity;
   private float[] floats;

   public BowAimbot() {
      super("BowAimbot", "Automatically aims your bow", ModuleCategory.COMBAT);
      CollapsibleSettingGroup collapsibleSettingGroup2 = new CollapsibleSettingGroup();
      this.collapsibleSettingGroup = collapsibleSettingGroup2.withDefaults(true, false);
      INSTANCE = this;
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "target", this::getTarget);
      this.registerSettings(this.collapsibleSettingGroup, this.extrapolation);
   }

   public float[] getAimRotations() {
      return this.floats;
   }

   public boolean hasTarget() {
      if (this.floats != null) {
         return true;
      } else {
         return false;
      }
   }

   public LivingEntity getTarget() {
      return this.isToggled() ? this.livingEntity : null;
   }

   private LivingEntity findTarget() {
      LivingEntity living = null;
      double d = 100.0;
      boolean flag = false;
      boolean flag2 = false;
      Iterator it = WorldUtils.getEntities().iterator();

      label52:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            Entity entity;
            if (!((entity = (Entity)it.next()) instanceof LivingEntity)) {
               continue label52;
            }

            LivingEntity living2 = (LivingEntity)entity;
            if (!this.collapsibleSettingGroup.matches(living2)) {
               it2 = it;
            } else {
               if (entity instanceof Player player && this.collapsibleSettingGroup.shouldPrioritizeEnemies()) {
                  flag = RusherHackAPI.getRelationManager().isEnemy(player.getName().getString());
               }

               if (!flag && flag2) {
                  it2 = it;
               } else {
                  if (Globals.mc.player.hasLineOfSight(entity)) {
                     double d2;
                     if ((d2 = Globals.mc.player.getEyePosition().distanceTo(entity.position())) < d || flag && !flag2) {
                        d = d2;
                        living = living2;
                     }

                     flag2 = flag;
                     continue label52;
                  }

                  it2 = it;
               }
            }
         }

         return living;
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      this.livingEntity = null;
      this.floats = null;
      if (Globals.mc.player.isUsingItem()) {
         if (ItemUtils.isRangedWeapon(Globals.mc.player.getItemInHand(Globals.mc.player.getUsedItemHand()))) {
            this.livingEntity = this.findTarget();
            if (this.livingEntity != null) {
               Vec3 vec;
               float[] floats2 = RotationUtils.getRotations(vec = MotionPredictor.predictEntityPosition(this.livingEntity.getBoundingBox().getCenter(), this.livingEntity, this.extrapolation.getValue()));
               floats2[1] = (float)(floats2[1] + Globals.mc.player.getEyePosition().distanceTo(vec) * -0.15F);
               IRotationManager rotationManager = RusherHackAPI.getRotationManager();
               float f2 = floats2[0];
               rotationManager.updateRotation(f2, floats2[1]);
               this.floats = floats2;
            }
         }
      }
   }
}
