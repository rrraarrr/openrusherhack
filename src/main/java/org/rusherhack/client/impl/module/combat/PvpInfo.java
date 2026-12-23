package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.util.CustomFakePlayer;
import org.rusherhack.client.impl.util.switchmap.PvpInfoSwitchMap;
import java.util.Collections;
import java.util.Iterator;
import java.util.Queue;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.ItemEnchantHelper;
import org.rusherhack.client.NametagUtils;
import org.rusherhack.client.ProjectilePredictor;
import org.rusherhack.client.TargetUtils;
import org.rusherhack.client.PredictedPath;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.world.EventEntity$Add;
import org.rusherhack.client.api.events.world.EventEntity$Remove;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.impl.events.game.EventPlayerRespawn;
import org.rusherhack.client.impl.events.game.EventUseItemFinish;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Pair;

public final class PvpInfo extends ToggleableModule {
   private final BooleanSetting strengthDetect = new BooleanSetting("StrengthDetect", true);
   private boolean playSoundPending;
   private final BooleanSetting pearls = new BooleanSetting("Pearls", true);
   private final BooleanSetting visualRange = new BooleanSetting("VisualRange", false);
   private final BooleanSetting absorption = new BooleanSetting("Absorption", true);
   private final BooleanSetting potions = new BooleanSetting("Potions", true);
   private final BooleanSetting selfRunOut = new BooleanSetting("SelfRunOut", false);
   private final BooleanSetting strength = new BooleanSetting("Strength", true);
   private final BooleanSetting ignoreFriends = new BooleanSetting("IgnoreFriends", false);
   private final Queue<Pair<Player, Projectile>> pairQueue;
   private final BooleanSetting sound = new BooleanSetting("Sound", false);
   private final BooleanSetting totemPops = new BooleanSetting("TotemPops", true);
   private final BooleanSetting booleanSetting = new BooleanSetting("32k Detect", false);
   private final BooleanSetting selfPops = new BooleanSetting("SelfPops", true);
   private final Set<Player> playerSet;

   @Subscribe
   private void onEntityAdd(EventEntity$Add add) {
      Player player;
      Entity entity;
      if ((Boolean)this.visualRange.getValue()
         && !(Globals.mc.screen instanceof DeathScreen)
         && (entity = add.getEntity()) instanceof Player
         && !((player = (Player)entity) instanceof LocalPlayer)
         && !(player instanceof CustomFakePlayer)
         && (!(Boolean)this.ignoreFriends.getValue() || !RusherHackAPI.getRelationManager().isFriend(player))) {
         if ((Boolean)this.sound.getValue()) {
            this.playSoundPending = true;
         }

         String str = player.getDisplayName().getString() + " just entered visual range";
         this.sendNotification(NotificationType.WARNING, str, player.getId());
      }

      Entity entity2;
      Player player2;
      ThrownEnderpearl thrownEnderpearl;
      if ((Boolean)this.pearls.getValue()
         && (entity2 = add.getEntity()) instanceof ThrownEnderpearl
         && (player2 = TargetUtils.getNearestPlayer(thrownEnderpearl = (ThrownEnderpearl)entity2)) != null
         && !player2.equals(Globals.mc.player)
         && player2.getEyePosition().distanceTo(thrownEnderpearl.position()) < 2.0) {
         this.pairQueue.add(new Pair<>(player2, thrownEnderpearl));
      }
   }

   @Subscribe
   private void onEntityRemove(EventEntity$Remove remove) {
      Entity entity;
      Player player;
      if ((Boolean)this.visualRange.getValue()
         && !(Globals.mc.screen instanceof DeathScreen)
         && (entity = remove.getEntity()) instanceof Player
         && !((player = (Player)entity) instanceof LocalPlayer)
         && !(player instanceof CustomFakePlayer)
         && (!(Boolean)this.ignoreFriends.getValue() || !RusherHackAPI.getRelationManager().isFriend(player))) {
         String str = player.getDisplayName().getString() + " just left visual range";
         this.sendNotification(NotificationType.INFO, str, player.getId());
      }
   }

   @Subscribe
   private void onUseItemFinish(EventUseItemFinish event) {
      if ((Boolean)this.potions.getValue() && (Boolean)this.strengthDetect.getValue() && !event.getLivingEntity().equals(Globals.mc.player)) {
         ItemStack stack;
         if ((stack = event.getItemStack()).has(DataComponents.POTION_CONTENTS)) {
            Iterator it = stack.get(DataComponents.POTION_CONTENTS).getAllEffects().iterator();

            while (it.hasNext()) {
               if (((MobEffectInstance)it.next()).getEffect() == MobEffects.STRENGTH) {
                  this.sendNotification(NotificationType.WARNING, event.getLivingEntity().getDisplayName().getString() + " just drank a strength potion!");
                  return;
               }
            }
         }
      }
   }

   public PvpInfo() {
      super("PvpInfo", "Sends you messages with info relating to pvp", ModuleCategory.COMBAT);
      this.playerSet = Collections.newSetFromMap(new WeakHashMap<>());
      this.pairQueue = new ConcurrentLinkedQueue<>();
      this.playSoundPending = false;
      this.potions.addSubSettings(this.strengthDetect, this.selfRunOut);
      this.selfRunOut.addSubSettings(this.strength, this.absorption);
      this.visualRange.addSubSettings(this.sound, this.ignoreFriends);
      this.registerSettings(this.potions, this.pearls, this.visualRange, this.totemPops, this.selfPops, this.booleanSetting);
   }

   @Subscribe
   private void onPlayerRespawn(EventPlayerRespawn event) {
      Player player = event.getPlayer();
      int n;
      int n2 = n = NametagUtils.nametagUtils.getTotemPops(player);
      String str = "totem" + (n2 > 1 ? "s" : "");
      if (player.equals(Globals.mc.player) && (Boolean)this.selfPops.getValue()) {
         NotificationType notificationType = NotificationType.WARNING;
         Object[] args = new Object[]{n, null};
         args[1] = str;
         this.sendNotification(notificationType, String.format("You have popped %s %s!", args), player.getId());
      } else {
         if (!player.equals(Globals.mc.player) && (Boolean)this.totemPops.getValue()) {
            NotificationType notificationType2 = NotificationType.INFO;
            Object[] args2 = new Object[]{player.getName().getString(), null, null};
            args2[1] = n;
            args2[2] = str;
            this.sendNotification(notificationType2, String.format("%s has popped %s %s!", args2), player.getId());
         }
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      boolean flag = false;
      long l = 109369103045297L;
      if (this.playSoundPending) {
         Globals.mc.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
         this.playSoundPending = false;
      }

      if ((Boolean)this.potions.getValue() && (Boolean)this.selfRunOut.getValue()) {
         Iterator it = Globals.mc.player.getActiveEffectsMap().entrySet().iterator();

         while (it.hasNext()) {
            Entry entry;
            Entry entry2;
            label123: {
               if (((Holder)(entry = (Entry)it.next()).getKey()).equals(MobEffects.STRENGTH) && (Boolean)this.strength.getValue()) {
                  if (((MobEffectInstance)entry.getValue()).getDuration() == 200) {
                     entry2 = entry;
                     this.sendNotification(NotificationType.WARNING, "You are going to run out of the Strength effect in 10 seconds!");
                     break label123;
                  }

                  if (((MobEffectInstance)entry.getValue()).getDuration() == 2) {
                     this.sendNotification(NotificationType.WARNING, "You have ran out of the Strength effect!");
                  }
               }

               entry2 = entry;
            }

            if (((Holder)entry2.getKey()).equals(MobEffects.ABSORPTION) && (Boolean)this.absorption.getValue()) {
               if (((MobEffectInstance)entry.getValue()).getDuration() == 200) {
                  this.sendNotification(NotificationType.WARNING, "You are going to run out of the Absorption effect in 10 seconds!");
               } else if (((MobEffectInstance)entry.getValue()).getDuration() == 2) {
                  this.sendNotification(NotificationType.WARNING, "You have ran out of the Absorption effect!");
               }
            }
         }
      }

      if ((Boolean)this.booleanSetting.getValue()) {
         Iterator it2 = WorldUtils.getEntities().iterator();

         label113:
         while (true) {
            Iterator it3 = it2;

            while (true) {
               if (!it3.hasNext()) {
                  break label113;
               }

               Entity entity;
               if (!((entity = (Entity)it2.next()) instanceof Player)) {
                  break;
               }

               Player player;
               if (!(player = (Player)entity).equals(Globals.mc.player)) {
                  ItemStack stack = player.getMainHandItem();
                  boolean flag2 = false;
                  Iterator it4 = stack.getEnchantments().keySet().iterator();

                  while (true) {
                     if (!it4.hasNext()) {
                        flag = flag2;
                        break;
                     }

                     if (ItemEnchantHelper.getLevel((Holder<Enchantment>)it4.next(), stack) > 9) {
                        flag = flag2 = true;
                        break;
                     }
                  }

                  if (flag && !this.playerSet.contains(player)) {
                     this.sendNotification(NotificationType.WARNING, player.getDisplayName().getString() + " is holding an illegal item!");
                     this.playerSet.add(player);
                  } else if (!flag2 && this.playerSet.contains(player)) {
                     this.sendNotification(NotificationType.INFO, player.getDisplayName().getString() + " is no longer holding an illegal item!");
                     this.playerSet.remove(player);
                  }
                  break;
               }

               it3 = it2;
            }
         }
      }

      if ((Boolean)this.pearls.getValue() && !this.pairQueue.isEmpty()) {
         Pair pair;
         Player player2 = (Player)(pair = this.pairQueue.peek()).getA();
         Projectile projectile = (Projectile)pair.getB();
         if (player2 == null || projectile == null) {
            this.pairQueue.poll();
            return;
         }

         if (projectile.tickCount < 5) {
            return;
         }

         this.pairQueue.poll();

         try {
            PredictedPath predictedPath = ProjectilePredictor.predictProjectile(projectile, 100);
            String str;
            switch (PvpInfoSwitchMap.ints[predictedPath.getHitResult().getType().ordinal()]) {
               case 1:
                  String str2 = player2.getDirection().getName() + (player2.getXRot() > 0.0F ? ", downwards" : ", upwards");
                  short s = 10545;
                  Vec3 vec = predictedPath.getHitResult().getLocation();
                  long l2 = 677485780406337986L ^ l;
                  int n = (int)vec.x;
                  int n2 = (int)vec.y;
                  int n3 = (int)vec.z;
                  int n4 = n2;
                  int n5 = n;
                  String str3 = str2;
                  str = "towards " + str3 + " (X: " + n5 + ", Y: " + n4 + ", Z: " + n3 + ")";
                  break;
               case 2:
                  BlockPos pos;
                  int x = (pos = ((EntityHitResult)predictedPath.getHitResult()).getEntity().blockPosition()).getX();
                  int z = pos.getZ();
                  int y = pos.getY();
                  int n6 = x;
                  str = "at (X: " + n6 + ", Y: " + y + ", Z: " + z + ")";
                  break;
               case 3:
                  BlockPos pos2;
                  int x2 = (pos2 = ((BlockHitResult)predictedPath.getHitResult()).getBlockPos()).getX();
                  int z2 = pos2.getZ();
                  int y2 = pos2.getY();
                  int n7 = x2;
                  str = "at (X: " + n7 + ", Y: " + y2 + ", Z: " + z2 + ")";
                  break;
               default:
                  throw new MatchException(null, null);
            }

            String str4 = str;
            this.sendNotification(NotificationType.INFO, player2.getName().getString() + " threw a pearl " + str4);
            return;
         } catch (Throwable e) {
            this.logger.error("Error getting pearl path", new Object[]{e});
         }
      }
   }
}
