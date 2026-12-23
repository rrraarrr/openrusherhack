package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.manager.ServerState;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import org.rusherhack.client.impl.util.AuraTargetFilterGroup;
import org.rusherhack.client.impl.module.movement.Speed;
import org.rusherhack.client.impl.module.player.AutoEat;
import org.rusherhack.client.impl.module.player.Reach;

import java.util.Iterator;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.entity.IMixinLivingEntity;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.internal.EventBaritoneControl;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class Aura extends ToggleableModule {
   private final BooleanSetting keepSprint = new BooleanSetting("KeepSprint", "Prevents the game from cancelling your sprint", true);
   private final BooleanSetting weaponCheck = new BooleanSetting("WeaponCheck", "Only attack while holding a weapon", false);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private Entity entity;
   private final BooleanSetting hitDelay = new BooleanSetting("HitDelay", true);
   private final EnumSetting<AuraTiming> timing = new EnumSetting<>("Timing", "Timing method used for attacking", AuraTiming.VANILLA);
   private final BooleanSetting autoBlock = new BooleanSetting("AutoBlock", "Automatically block with your shield", true);
   private final BooleanSetting pauseWhileEating = new BooleanSetting("PauseWhileEating", true);
   private final Timer timer = new Timer();
   private final NumberSetting<Integer> ticks = new NumberSetting<>("Ticks", 1, 0, 20).setVisibility(() -> this.mode.getValue().equals(AuraMode.TICK));
   private final NumberSetting<Float> multiplier = new NumberSetting<>("Multiplier", 1.0F, 0.0F, 1.0F).incremental(0.1).setVisibility(() -> this.mode.getValue().equals(AuraMode.MULTIPLIER));
   private final EnumSetting<AuraPriority> priority = new EnumSetting<>("Priority", AuraPriority.ANGLE);
   private final NumberSetting<Float> reach = new NumberSetting<>("Reach", 3.0F, 0.0F, 6.0F);
   public static Aura INSTANCE;
   private final BooleanSetting tPSSync = new BooleanSetting("TPS Sync", "Sync attack speed with server tps", false);
   public final BooleanSetting armorStands = new BooleanSetting("ArmorStands", false);
   private final CollapsibleSettingGroup collapsibleSettingGroup;
   private final EnumSetting<AuraMode> mode = new EnumSetting<>("Mode", AuraMode.MULTIPLIER);
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 180.0F, 20.0F, 180.0F).incremental(1.0);
   private final BooleanSetting disableOnDeath = new BooleanSetting("DisableOnDeath", true);
   private final BooleanSetting pauseBaritone = new BooleanSetting("PauseBaritone", false);

   public Aura() {
      super("Aura", "Automatically attack entities nearby", ModuleCategory.COMBAT);
      AuraTargetFilterGroup auraTargetFilterGroup = new AuraTargetFilterGroup(this);
      CollapsibleSettingGroup collapsibleSettingGroup2 = auraTargetFilterGroup.withDefaults(true, false);
      this.collapsibleSettingGroup = collapsibleSettingGroup2.withProjectiles(true);
      this.entity = null;
      INSTANCE = this;
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "target", this::getTarget);
      this.hitDelay.addSubSettings(this.mode, this.multiplier, this.ticks, this.tPSSync);
      this.rotate.addSubSettings(this.speed, this.timing);
      this.collapsibleSettingGroup.addSubSettings(this.armorStands, this.priority);
      this.registerSettings(this.reach, this.hitDelay, this.autoBlock, this.keepSprint, this.weaponCheck, this.rotate, this.collapsibleSettingGroup, this.pauseWhileEating, this.disableOnDeath);
      if (RusherHackClient.BARITONE_LOADED) {
         this.registerSettings(new Setting[]{this.pauseBaritone});
      }
   }

   public Entity getTarget() {
      return this.isToggled() ? this.entity : null;
   }

   @Subscribe(stage = Stage.POST, priority = -100)
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (this.entity != null) {
         if (this.canAttack() && this.timing.getValue() == AuraTiming.SEQUENTIAL) {
            this.attack(this.entity);
         }

         if ((Boolean)this.autoBlock.getValue()
            && Globals.mc.player.getOffhandItem().is(Items.SHIELD)
            && !Globals.mc.player.isUsingItem()
            && !Globals.mc.player.getCooldowns().isOnCooldown(Globals.mc.player.getOffhandItem())) {
            Globals.mc.gameMode.useItem(Globals.mc.player, InteractionHand.OFF_HAND);
         }
      }
   }

   @Subscribe(priority = -1)
   private void onUpdate(EventUpdate event) {
      if ((Boolean)this.disableOnDeath.getValue() && Globals.mc.player.getHealth() <= 0.0) {
         this.toggle();
      } else if (!Globals.mc.player.isSpectator() && Globals.mc.gameMode.getPlayerMode() != GameType.SPECTATOR) {
         ItemStack stack = Globals.mc.player.getMainHandItem();
         boolean flag = !((Boolean)this.weaponCheck.getValue() && !ItemUtils.isMeleeWeapon(stack));

         boolean flag2 = flag;
         if ((Boolean)this.pauseWhileEating.getValue() && AutoEat.INSTANCE.isEating()) {
            flag = false;
         } else {
            flag = true;
         }

         boolean flag3 = flag;
         if (flag2 && flag3) {
            this.entity = this.findTarget();
            if (this.entity != null) {
               if ((Boolean)this.rotate.getValue()) {
                  RusherHackAPI.getRotationManager().updateRotation(this.entity, this.speed.getValue());
               }

               if (this.canAttack() && this.timing.getValue() == AuraTiming.VANILLA) {
                  this.attack(this.entity);
               }
            }
         }
      }
   }

   @Override
   public String getMetadata() {
      return this.entity != null ? this.entity.getName().getString() : "";
   }

   private boolean canAttack() {
      if (Criticals.INSTANCE.isDelayingAttack()) {
         return false;
      }

      if (!(Boolean)this.hitDelay.getValue()) {
         return true;
      }

      int n = ((IMixinLivingEntity)Globals.mc.player).getAttackStrengthTicker();
      float f = this.tPSSync.getValue() ? ServerState.serverState.getTPS() / 20.0F : 1.0F;
      if (this.mode.getValue().equals(AuraMode.TICK)) {
         if (n >= this.ticks.getValue().intValue() * f) {
            return true;
         } else {
            return false;
         }
      } else if (Math.max(0.0F, n / Globals.mc.player.getCurrentItemAttackStrengthDelay()) * f >= this.multiplier.getValue()) {
         return true;
      } else {
         return false;
      }
   }

   private Entity findTarget() {
      Entity entity2 = null;
      float f = 999.0F;
      float f2 = 999.0F;
      float f3 = 999.0F;
      boolean flag = false;
      Iterator it = WorldUtils.getEntities().iterator();

      label77:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            Entity entity3;
            if ((entity3 = (Entity)it.next()) == null) {
               continue label77;
            }

            if (!this.collapsibleSettingGroup.matches(entity3)) {
               it2 = it;
            } else {
               boolean flag2 = false;
               if (entity3 instanceof Player player && this.collapsibleSettingGroup.shouldPrioritizeEnemies()) {
                  flag2 = RusherHackAPI.getRelationManager().isEnemy(player.getName().getString());
               }

               if (!flag2 && flag) {
                  it2 = it;
               } else {
                  float f4;
                  if (!((f4 = RaycastHelper.getDistanceToEntity(entity3)) > this.reach.getValue())) {
                     switch ((AuraPriority)this.priority.getValue()) {
                        case ANGLE:
                           float f5;
                           if ((f5 = RotationHelper.getAngleDistance(entity3.getBoundingBox().getCenter(), false)) < f || flag2 && !flag) {
                              f = f5;
                              flag = flag2;
                              entity2 = entity3;
                           }
                           continue label77;
                        case DISTANCE:
                           if (f4 < f3 || flag2 && !flag) {
                              f3 = f4;
                              flag = flag2;
                              entity2 = entity3;
                           }
                           continue label77;
                        case HEALTH:
                           LivingEntity living;
                           float f6 = entity3 instanceof LivingEntity ? (living = (LivingEntity)entity3).getHealth() + living.getAbsorptionAmount() : 1.0F;
                           if (f6 < f2 || flag2 && !flag) {
                              f2 = f6;
                              flag = flag2;
                              entity2 = entity3;
                           }
                        default:
                           continue label77;
                     }
                  }

                  it2 = it;
               }
            }
         }

         return entity2;
      }
   }

   private void attack(Entity entity2) {
      if (!(Boolean)this.rotate.getValue() || RusherHackAPI.getRotationManager().isLookingAt(entity2)) {
         boolean flag = Globals.mc.player.isSprinting();
         Globals.mc.gameMode.attack(Globals.mc.player, entity2);
         Globals.mc.player.swing(InteractionHand.MAIN_HAND);
         if ((Boolean)this.keepSprint.getValue() && !Criticals.INSTANCE.shouldPauseSprint()) {
            Globals.mc.player.setSprinting(flag);
         }

         this.timer.reset();
      }
   }

   @Subscribe
   private void onBaritoneControl(EventBaritoneControl event) {
      if ((Boolean)this.pauseBaritone.getValue() && this.entity != null) {
         event.setCancelled(true);
      }
   }

   @Override
   public void onDisable() {
      this.entity = null;
   }
}
