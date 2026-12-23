package org.rusherhack.client.impl.module.client;
import org.rusherhack.client.impl.util.enums.FakePlayerMarkerMode;
import org.rusherhack.client.impl.module.movement.Speed;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.feature.module.Module;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.system.Entities;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class EntitiesModule extends Module implements Entities {
   public final BooleanSetting damage;
   private final BooleanSetting rabbits;
   private final BooleanSetting zombies;
   private final BooleanSetting bats;
   private final BooleanSetting mules;
   private final BooleanSetting blazes;
   private final BooleanSetting zombiePigmen2;
   private final BooleanSetting cows;
   private final BooleanSetting wolves2;
   private final BooleanSetting ghasts;
   private final BooleanSetting creepers2;
   private final BooleanSetting endermen2;
   public static EntitiesModule INSTANCE;
   private final BooleanSetting oceanic;
   private final BooleanSetting witherSkeletons;
   private final BooleanSetting zombiePigmen;
   private final BooleanSetting ocelots;
   private final BooleanSetting projectiles;
   private final BooleanSetting polarBears;
   private final BooleanSetting enderDragon;
   private final BooleanSetting bosses;
   private final BooleanSetting passives;
   private final BooleanSetting shulkers;
   private final BooleanSetting bees;
   public final NumberSetting<Float> speed;
   private final BooleanSetting silverfish;
   private final BooleanSetting minecarts;
   private final BooleanSetting sheep;
   private final BooleanSetting foxes;
   private final BooleanSetting turtles;
   private final BooleanSetting parrots;
   private final BooleanSetting horses;
   private final BooleanSetting strays;
   private final BooleanSetting slimes;
   private final BooleanSetting villagers;
   private final BooleanSetting neutrals;
   private final BooleanSetting spiders;
   private final BooleanSetting vehicles;
   private final BooleanSetting llamas;
   private final BooleanSetting allays;
   private final BooleanSetting guardians;
   public final NumberSetting<Float> radius;
   private final BooleanSetting endermite;
   private final BooleanSetting squids;
   private final BooleanSetting chickens;
   private final BooleanSetting shulkerBullet;
   private final BooleanSetting pigs;
   private final BooleanSetting ironGolems;
   private final BooleanSetting hostiles;
   private final BooleanSetting withers;
   private final BooleanSetting axolotls;
   private final BooleanSetting boats;
   private final BooleanSetting vexes;
   private final BooleanSetting ironGolems2;
   public final NullSetting fakePlayers;
   private final BooleanSetting fireballs;
   private final BooleanSetting creepers;
   private final BooleanSetting wolves;
   public final EnumSetting<FakePlayerMarkerMode> movement;
   private final BooleanSetting camels;
   private final BooleanSetting donkeys;
   private final NullSetting angryNeutrals;
   private final BooleanSetting endermen;
   private final BooleanSetting witches;
   private final BooleanSetting pandas;
   private final BooleanSetting illagers;
   private static final long g = 400L;

   @Override
   public boolean isNeutralMob(Entity entity) {
      if (this.isHostileMob(entity)) {
         return false;
      }

      if (entity instanceof Llama) {
         return true;
      }

      if (!(entity instanceof NeutralMob) && !(entity instanceof Spider) && !(entity instanceof Piglin)) {
         return false;
      }

      return true;
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      ClientboundDamageEventPacket packet2;
      if ((packet = receive.getPacket()) instanceof ClientboundDamageEventPacket
         && (packet2 = (ClientboundDamageEventPacket)packet).entityId() == Globals.mc.player.getId()) {
         DamageSource damageSource;
         if ((damageSource = packet2.getSource(Globals.mc.level)) == null) {
            return;
         }

         Entity entity;
         if ((entity = damageSource.getEntity()) instanceof NeutralMob) {
            NeutralMob neutralMob;
            if (!(neutralMob = (NeutralMob)entity).isAngry()) {
               neutralMob.setTimeToRemainAngry(g);
            }

            if (neutralMob.getPersistentAngerTarget() == null) {
               neutralMob.setPersistentAngerTarget(EntityReference.of(Globals.mc.player));
            }
         }
      }
   }

   @Override
   public boolean isProjectileEntity(Entity entity) {
      return entity instanceof Projectile;
   }

   @Override
   public boolean isVehicleEntity(Entity entity) {
      if (!(entity instanceof AbstractMinecart) && !(entity instanceof Boat)) {
         return false;
      }

      return true;
   }

   @Override
   public boolean isPassiveMob(Entity entity) {
      if (this.isHostileMob(entity)) {
         return false;
      }

      if (entity instanceof Llama) {
         return false;
      }

      if (!(entity instanceof Animal)
         && !(entity instanceof WaterAnimal)
         && !(entity instanceof AgeableWaterCreature)
         && !(entity instanceof AbstractVillager)
         && !(entity instanceof Allay)
         && !(entity instanceof Bat)) {
         return false;
      }

      return true;
   }

   @Override
   public boolean isHostileMob(Entity entity) {
      Spider spider;
      if (entity instanceof Spider && (spider = (Spider)entity).getLightLevelDependentMagicValue() < 0.5F) {
         return true;
      }

      Piglin piglin;
      if (entity instanceof Piglin && !(piglin = (Piglin)entity).isBaby() && !PiglinAi.isWearingSafeArmor(Globals.mc.player)) {
         return true;
      }

      if (entity instanceof NeutralMob neutralMob) {
         if (!Globals.mc.player.canBeSeenAsEnemy()) {
            return false;
         }

         Wolf wolf;
         if (entity instanceof Wolf && (wolf = (Wolf)entity).isOwnedBy(Globals.mc.player) && wolf.isTame()) {
            return false;
         }

         if (neutralMob.getPersistentAngerTarget() != null) {
            return neutralMob.getPersistentAngerTarget().matches(Globals.mc.player);
         }
      }

      Mob mob;
      if (entity instanceof Mob && (mob = (Mob)entity).isAggressive()) {
         return true;
      } else {
         return entity instanceof Enemy;
      }
   }

   public EntitiesModule() {
      super("Entities", "Control entity preferences", ModuleCategory.CLIENT);
      this.passives = new BooleanSetting("Passives", true);
      this.allays = new BooleanSetting("Allays", true);
      this.axolotls = new BooleanSetting("Axolotls", true);
      this.bats = new BooleanSetting("Bats", true);
      this.camels = new BooleanSetting("Camels", true);
      this.chickens = new BooleanSetting("Chickens", true);
      this.cows = new BooleanSetting("Cows", true);
      this.foxes = new BooleanSetting("Foxes", true);
      this.ocelots = new BooleanSetting("Ocelots", true);
      this.pandas = new BooleanSetting("Pandas", true);
      this.pigs = new BooleanSetting("Pigs", true);
      this.rabbits = new BooleanSetting("Rabbits", true);
      this.sheep = new BooleanSetting("Sheep", true);
      this.turtles = new BooleanSetting("Turtles", true);
      this.villagers = new BooleanSetting("Villagers", true);
      this.horses = new BooleanSetting("Horses", true);
      this.donkeys = new BooleanSetting("Donkeys", true);
      this.mules = new BooleanSetting("Mules", true);
      this.llamas = new BooleanSetting("Llamas", true);
      this.parrots = new BooleanSetting("Parrots", true);
      this.oceanic = new BooleanSetting("Oceanic", true);
      this.squids = new BooleanSetting("Squids", true);
      this.neutrals = new BooleanSetting("Neutrals", true);
      this.bees = new BooleanSetting("Bees", true);
      this.wolves = new BooleanSetting("Wolves", true);
      this.ironGolems = new BooleanSetting("IronGolems", true);
      this.endermen = new BooleanSetting("Endermen", true);
      this.zombiePigmen = new BooleanSetting("ZombiePigmen", true);
      this.polarBears = new BooleanSetting("PolarBears", true);
      this.hostiles = new BooleanSetting("Hostiles", true);
      this.zombies = new BooleanSetting("Zombies", true);
      this.creepers = new BooleanSetting("Creepers", true);
      this.creepers2 = new BooleanSetting("Creepers", true);
      this.spiders = new BooleanSetting("Spiders", true);
      this.witherSkeletons = new BooleanSetting("WitherSkeletons", true);
      this.blazes = new BooleanSetting("Blazes", true);
      this.illagers = new BooleanSetting("Illagers", true);
      this.vexes = new BooleanSetting("Vexes", true);
      this.witches = new BooleanSetting("Witches", true);
      this.slimes = new BooleanSetting("Slimes", true);
      this.silverfish = new BooleanSetting("Silverfish", true);
      this.guardians = new BooleanSetting("Guardians", true);
      this.endermite = new BooleanSetting("Endermite", true);
      this.ghasts = new BooleanSetting("Ghasts", true);
      this.shulkers = new BooleanSetting("Shulkers", true);
      this.strays = new BooleanSetting("Strays", true);
      this.angryNeutrals = new NullSetting("AngryNeutrals");
      this.wolves2 = new BooleanSetting("Wolves", true);
      this.zombiePigmen2 = new BooleanSetting("ZombiePigmen", true);
      this.endermen2 = new BooleanSetting("Endermen", true);
      this.ironGolems2 = new BooleanSetting("IronGolems", true);
      this.bosses = new BooleanSetting("Bosses", true);
      this.enderDragon = new BooleanSetting("EnderDragon", true);
      this.withers = new BooleanSetting("Withers", true);
      this.projectiles = new BooleanSetting("Projectiles", true);
      this.shulkerBullet = new BooleanSetting("ShulkerBullet", true);
      this.fireballs = new BooleanSetting("Fireballs", true);
      this.vehicles = new BooleanSetting("Vehicles", true);
      this.boats = new BooleanSetting("Boats", true);
      this.minecarts = new BooleanSetting("Minecarts", true);
      this.fakePlayers = new NullSetting("FakePlayers");
      this.damage = new BooleanSetting("Damage", true);
      this.movement = new EnumSetting<>("Movement", FakePlayerMarkerMode.OFF);
      this.radius = new NumberSetting<>("Radius", 5.0F, 0.1F, 10.0F).setVisibility(() -> {
         if (this.movement.getValue() == FakePlayerMarkerMode.CIRCLE) {
            return true;
         } else {
            return false;
         }
      });
      this.speed = new NumberSetting<>("Speed", 1.0F, 0.1F, 5.0F).setVisibility(() -> {
         if (this.movement.getValue() != FakePlayerMarkerMode.OFF) {
            return true;
         } else {
            return false;
         }
      });
      INSTANCE = this;
      this.fakePlayers.addSubSettings(this.damage, this.movement, this.radius, this.speed);
      this.registerSettings(new Setting[]{this.fakePlayers});
   }
}
