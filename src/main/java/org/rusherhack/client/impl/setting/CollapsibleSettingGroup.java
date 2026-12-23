package org.rusherhack.client.impl.setting;

import java.util.Iterator;
import java.util.function.BooleanSupplier;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.rusherhack.client.FakePlayerEntity;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.system.Entities;
import org.rusherhack.client.api.system.IRelationManager;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.Setting;

public class CollapsibleSettingGroup extends NullSetting implements Globals {
   public BooleanSetting projectiles;
   public BooleanSetting booleanSetting;
   public BooleanSetting endCrystals;
   public BooleanSetting items;
   public BooleanSetting booleanSetting2;
   public BooleanSetting booleanSetting3;
   public boolean ignoreDying;
   public BooleanSetting players = null;
   public BooleanSetting booleanSetting4;
   public BooleanSetting neutrals;
   public BooleanSetting booleanSetting5;
   public BooleanSetting hostiles;
   public BooleanSetting booleanSetting6;
   public BooleanSetting vehicles;
   public BooleanSetting booleanSetting7;
   public BooleanSetting passives;
   public BooleanSetting others;

   public CollapsibleSettingGroup withHostiles(boolean flag) {
      if (this.hostiles != null) {
         this.getSubSettings().remove(this.hostiles);
      }

      this.hostiles = new BooleanSetting("Hostiles", flag);
      this.addSubSettings(new Setting[]{this.hostiles});
      return this;
   }

   public CollapsibleSettingGroup withDefaults(boolean flag, boolean flag2) {
      boolean flag3 = true;
      boolean flag4;
      if (!flag) {
         flag4 = true;
         flag3 = flag;
      } else {
         flag4 = false;
         flag3 = flag;
      }

      this.withPlayers(true, flag4, flag3, flag, flag);
      this.withHostiles(true);
      boolean flag5;
      if (!flag) {
         flag5 = true;
         flag3 = true;
         flag4 = flag;
      } else {
         flag5 = false;
         flag4 = flag;
      }

      this.withPassives(flag5, flag4);
      if (!flag) {
         flag5 = true;
         flag3 = true;
      } else {
         flag5 = false;
      }

      this.withNeutrals(flag5);
      if (!flag) {
         flag5 = true;
         flag3 = true;
      } else {
         flag5 = false;
      }

      this.withVehicles(flag5);
      if (!flag) {
         this.withEndCrystals(false);
         this.withItems(true);
         this.withProjectiles(true);
         this.withOthers(flag2);
         return this;
      } else {
         this.withIgnoreDying();
         this.withIgnoreNamed(false);
         return this;
      }
   }

   public boolean matches(Entity entity) {
      if (!entity.isAlive()) {
         return false;
      }

      LivingEntity living;
      if (this.ignoreDying && entity instanceof LivingEntity && (living = (LivingEntity)entity).isDeadOrDying()) {
         return false;
      }

      if (entity instanceof LocalPlayer) {
         if (this.booleanSetting3 != null && (Boolean)this.booleanSetting3.getValue()) {
            return true;
         } else {
            return false;
         }
      } else {
         FakePlayerEntity fakePlayerEntity;
         if (entity instanceof FakePlayerEntity && !(fakePlayerEntity = (FakePlayerEntity)entity).isCustom()) {
            return false;
         }

         if (Globals.mc.player != null && Globals.mc.player.getVehicle() != null && Globals.mc.player.getVehicle().equals(entity)) {
            return false;
         }

         if (this.booleanSetting4 != null && (Boolean)this.booleanSetting4.getValue() && !(entity instanceof Player) && entity.hasCustomName()) {
            return false;
         }

         Entities entities = RusherHackAPI.entities();
         if (this.players != null && entity instanceof Player player) {
            if (!(Boolean)this.players.getValue()) {
               return false;
            }

            if (this.booleanSetting5 != null && !this.booleanSetting5.isHidden() && (Boolean)this.booleanSetting5.getValue() && player.isCreative()) {
               return false;
            }

            IRelationManager relationManager = RusherHackAPI.getRelationManager();
            if (this.booleanSetting2 != null && !this.booleanSetting2.isHidden() && (Boolean)this.booleanSetting2.getValue() && relationManager.isFriend(player.getName().getString())) {
               return false;
            }

            if (this.shouldPrioritizeEnemies() && (Boolean)this.booleanSetting7.getValue() && !relationManager.isEnemy(player.getName().getString())) {
               return false;
            }

            return true;
         } else {
            if (this.hostiles != null && entities.isHostileMob(entity)) {
               return (Boolean)this.hostiles.getValue();
            }

            if (this.neutrals != null && entities.isNeutralMob(entity)) {
               return (Boolean)this.neutrals.getValue();
            }

            if (this.passives != null && entities.isPassiveMob(entity)) {
               if (this.booleanSetting != null && (Boolean)this.booleanSetting.getValue()) {
                  TamableAnimal tamableAnimal;
                  if (entity instanceof TamableAnimal && (tamableAnimal = (TamableAnimal)entity).isTame()) {
                     return false;
                  }

                  AbstractHorse abstractHorse;
                  if (entity instanceof AbstractHorse && (abstractHorse = (AbstractHorse)entity).isTamed()) {
                     return false;
                  }

                  OwnableEntity ownableEntity;
                  if (entity instanceof OwnableEntity && (ownableEntity = (OwnableEntity)entity).getOwnerReference() != null) {
                     return false;
                  }
               }

               return (Boolean)this.passives.getValue();
            } else if (this.vehicles != null && entities.isVehicleEntity(entity)) {
               return (Boolean)this.vehicles.getValue();
            } else if (this.endCrystals != null && entity instanceof EndCrystal) {
               return (Boolean)this.endCrystals.getValue();
            } else if (this.items != null && entity instanceof ItemEntity) {
               return (Boolean)this.items.getValue();
            } else if (this.projectiles != null && entities.isProjectileEntity(entity)) {
               return (Boolean)this.projectiles.getValue();
            } else if (this.others != null && (Boolean)this.others.getValue()) {
               return true;
            } else {
               return false;
            }
         }
      }
   }

   public CollapsibleSettingGroup withItems(boolean flag) {
      if (this.items != null) {
         this.getSubSettings().remove(this.items);
      }

      this.items = new BooleanSetting("Items", flag);
      this.addSubSettings(new Setting[]{this.items});
      return this;
   }

   public CollapsibleSettingGroup() {
      this("Targets", "Configure the entity types to target");
   }

   public CollapsibleSettingGroup(String str, String str2) {
      super(str, str2);
      this.booleanSetting3 = null;
      this.booleanSetting2 = null;
      this.booleanSetting6 = null;
      this.booleanSetting7 = null;
      this.booleanSetting5 = null;
      this.hostiles = null;
      this.passives = null;
      this.booleanSetting = null;
      this.neutrals = null;
      this.vehicles = null;
      this.endCrystals = null;
      this.items = null;
      this.projectiles = null;
      this.others = null;
      this.booleanSetting4 = null;
      this.ignoreDying = false;
   }

   public BooleanSetting getHostiles() {
      return this.hostiles;
   }

   public CollapsibleSettingGroup enableSelf() {
      if (this.booleanSetting3 != null) {
         this.booleanSetting3.setValue(true);
      }

      return this;
   }

   public CollapsibleSettingGroup withIgnoreDying() {
      this.ignoreDying = true;
      return this;
   }

   public CollapsibleSettingGroup withPassives(boolean flag, boolean flag2) {
      if (this.passives != null) {
         this.getSubSettings().remove(this.passives);
      }

      this.passives = new BooleanSetting("Passives", flag);
      if (flag2) {
         BooleanSetting setting = new BooleanSetting("IgnoreTamed", true);
         this.booleanSetting = setting;
         this.passives.addSubSettings(new Setting[]{setting});
      }

      this.addSubSettings(new Setting[]{this.passives});
      return this;
   }

   public CollapsibleSettingGroup withEndCrystals(boolean flag) {
      if (this.endCrystals != null) {
         this.getSubSettings().remove(this.endCrystals);
      }

      this.endCrystals = new BooleanSetting("EndCrystals", flag);
      this.addSubSettings(new Setting[]{this.endCrystals});
      return this;
   }

   public boolean shouldPrioritizeEnemies() {
      if (this.booleanSetting6 != null && !this.booleanSetting6.isHidden() && (Boolean)this.booleanSetting6.getValue()) {
         return true;
      } else {
         return false;
      }
   }

   public CollapsibleSettingGroup withIgnoreNamed(boolean flag) {
      if (this.booleanSetting4 != null) {
         this.getSubSettings().remove(this.booleanSetting4);
      }

      BooleanSetting setting = new BooleanSetting("IgnoreNamed", flag);
      this.booleanSetting4 = setting;
      this.addSubSettings(new Setting[]{setting});
      return this;
   }

   public BooleanSetting getPlayers() {
      return this.players;
   }

   public CollapsibleSettingGroup setVisibilityGroup(BooleanSupplier booleanSupplier) {
      return (CollapsibleSettingGroup)super.setVisibility(booleanSupplier);
   }

   public CollapsibleSettingGroup withVehicles(boolean flag) {
      if (this.vehicles != null) {
         this.getSubSettings().remove(this.vehicles);
      }

      this.vehicles = new BooleanSetting("Vehicles", flag);
      this.addSubSettings(new Setting[]{this.vehicles});
      return this;
   }

   public CollapsibleSettingGroup onChangeGroup(Runnable task) {

      for (Iterator it = this.getAllSubSettings().iterator(); it.hasNext(); ) {
         ((Setting)it.next()).onChange(task);
      }

      return this;
   }

   public CollapsibleSettingGroup withProjectiles(boolean flag) {
      if (this.projectiles != null) {
         this.getSubSettings().remove(this.projectiles);
      }

      this.projectiles = new BooleanSetting("Projectiles", flag);
      this.addSubSettings(new Setting[]{this.projectiles});
      return this;
   }

   public CollapsibleSettingGroup withNeutrals(boolean flag) {
      if (this.neutrals != null) {
         this.getSubSettings().remove(this.neutrals);
      }

      this.neutrals = new BooleanSetting("Neutrals", flag);
      this.addSubSettings(new Setting[]{this.neutrals});
      return this;
   }

   public CollapsibleSettingGroup withOthers(boolean flag) {
      if (this.others != null) {
         this.getSubSettings().remove(this.others);
      }

      this.others = new BooleanSetting("Others", flag);
      this.addSubSettings(new Setting[]{this.others});
      return this;
   }

   public CollapsibleSettingGroup withPlayers(boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5) {
      if (this.players != null) {
         this.getSubSettings().remove(this.players);
      }

      this.players = new BooleanSetting("Players", flag);
      if (flag2) {
         BooleanSetting setting = new BooleanSetting("Self", false);
         this.players.addSubSettings(new Setting[]{setting});
         this.booleanSetting3 = setting;
      }

      if (flag3) {
         BooleanSetting setting2 = new BooleanSetting("FriendProtect", true);
         this.players.addSubSettings(new Setting[]{setting2});
         this.booleanSetting2 = setting2;
      }

      if (flag4) {
         BooleanSetting setting3 = new BooleanSetting("PrioritizeEnemies", true);
         BooleanSetting setting4 = new BooleanSetting("EnemiesOnly", false);
         this.players.addSubSettings(new Setting[]{setting3});
         this.booleanSetting6 = setting3;
         this.booleanSetting6.addSubSettings(new Setting[]{setting4});
         this.booleanSetting7 = setting4;
      }

      if (flag5) {
         BooleanSetting setting5 = new BooleanSetting("IgnoreCreative", true);
         this.players.addSubSettings(new Setting[]{setting5});
         this.booleanSetting5 = setting5;
      }

      this.addSubSettings(new Setting[]{this.players});
      return this;
   }

   @Override
   public CollapsibleSettingGroup onChange(java.lang.Runnable task) { return this.onChangeGroup(task); }
   @Override
   public CollapsibleSettingGroup setVisibility(java.util.function.BooleanSupplier booleanSupplier) { return this.setVisibilityGroup(booleanSupplier); }
}
