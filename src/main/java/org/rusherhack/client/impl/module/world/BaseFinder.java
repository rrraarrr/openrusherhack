package org.rusherhack.client.impl.module.world;
import org.rusherhack.client.impl.manager.ServerState;
import java.io.File;
import java.time.Instant;
import java.util.Date;
import java.util.Iterator;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.animal.equine.Donkey;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.world.EventChunk$Load;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.IOUtils;
import org.rusherhack.core.utils.Timer;

public final class BaseFinder extends ToggleableModule {
   private final NumberSetting<Integer> llamas = new NumberSetting<>("Llamas", 2, 0, 100);
   private final BooleanSetting sound = new BooleanSetting("Sound", false);
   private final NumberSetting<Integer> spawners = new NumberSetting<>("Spawners", 3, 0, 10);
   private final Timer timer = new Timer();
   private static final File file = new File(RusherHackAPI.getConfigPath().toFile(), "basefinder");
   private final BooleanSetting endPortals = new BooleanSetting("EndPortals", true);
   private boolean playSoundPending;
   private final NumberSetting<Integer> shulkers = new NumberSetting<>("Shulkers", 5, 0, 100);
   private static final File file2 = new File(file, "Log.txt");
   private final BooleanSetting ignoreDungeonChests = new BooleanSetting("IgnoreDungeonChests", false);
   private final Timer timer2 = new Timer();
   private final BooleanSetting notification = new BooleanSetting("Notification", true);
   private final NumberSetting<Integer> chests = new NumberSetting<>("Chests", 10, 0, 100);
   private final NumberSetting<Integer> enderChests = new NumberSetting<>("EnderChests", 5, 0, 250);
   private final NumberSetting<Integer> hoppers = new NumberSetting<>("Hoppers", 3, 0, 300);
   private final NumberSetting<Integer> donkeys = new NumberSetting<>("Donkeys", 2, 0, 100);
   private final BooleanSetting logger = new BooleanSetting("Logger", true);
   private final BooleanSetting chestRequired = new BooleanSetting("ChestRequired", true);
   private final NumberSetting<Integer> skulls = new NumberSetting<>("Skulls", 1, 0, 100);
   private final NumberSetting<Integer> dispensers = new NumberSetting<>("Dispensers", 3, 0, 100);
   private final BooleanSetting beds = new BooleanSetting("Beds", true);
   private final BooleanSetting censorCoords = new BooleanSetting("CensorCoords", false);

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.playSoundPending) {
         Globals.mc.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
         this.playSoundPending = false;
      }
   }

   @Subscribe
   private void onChunkLoad(EventChunk$Load load) {
      if (this.timer.passed(1000.0)) {
         boolean flag = false;
         boolean flag2 = false;
         int n = 0;
         int n2 = 0;
         int n3 = 0;
         int n4 = 0;
         int n5 = 0;
         int n6 = 0;
         int n7 = 0;
         Iterator it = WorldUtils.getBlockEntities(false).iterator();

         label167:
         while (true) {
            Iterator it2 = it;

            while (it2.hasNext()) {
               BlockEntity blockEntity = (BlockEntity)it.next();
               if ((Boolean)this.beds.getValue() && blockEntity instanceof BedBlockEntity) {
                  flag = true;
               }

               if ((Boolean)this.endPortals.getValue() && blockEntity instanceof TheEndPortalBlockEntity) {
                  flag2 = true;
               }

               if (this.shulkers.getValue() != 0 && blockEntity instanceof ShulkerBoxBlockEntity) {
                  n++;
               }

               if (this.chests.getValue() != 0 && blockEntity instanceof ChestBlockEntity) {
                  if ((Boolean)this.ignoreDungeonChests.getValue()
                     && WorldUtils.getBlockEntities(false).stream().filter(a -> a instanceof SpawnerBlockEntity).anyMatch(a2 -> {
                        BlockEntity blockEntity2 = a2;
                        if (blockEntity2.getBlockPos().distManhattan(blockEntity.getBlockPos()) < 10) {
                           return true;
                        } else {
                           return false;
                        }
                     })) {
                     it2 = it;
                     continue;
                  }

                  n2++;
               }

               if (this.enderChests.getValue() != 0 && blockEntity instanceof EnderChestBlockEntity) {
                  n3++;
               }

               if (this.skulls.getValue() != 0 && blockEntity instanceof SkullBlockEntity) {
                  n4++;
               }

               if (this.spawners.getValue() != 0 && blockEntity instanceof SpawnerBlockEntity) {
                  n5++;
               }

               if (this.hoppers.getValue() != 0 && blockEntity instanceof HopperBlockEntity) {
                  n6++;
               }

               if (this.dispensers.getValue() != 0 && blockEntity instanceof DispenserBlockEntity) {
                  n7++;
               }
               continue label167;
            }

            int n8 = 0;
            int n9 = 0;
            Iterator it3 = WorldUtils.getEntities().iterator();

            label149:
            while (true) {
               for (Iterator it4 = it3; it4.hasNext(); it4 = it3) {
                  Entity entity;
                  if (!((entity = (Entity)it3.next()) instanceof Donkey) && !(entity instanceof Llama)) {
                     continue label149;
                  }

                  if (!(Boolean)this.chestRequired.getValue() || ((AbstractChestedHorse)entity).hasChest()) {
                     if (entity instanceof Donkey) {
                        n8++;
                     } else {
                        n9++;
                     }
                     continue label149;
                  }
               }

               if (flag) {
                  this.logFinding("There is a bed");
               }

               if (flag2) {
                  this.logFinding("There is an end portal");
               }

               if (this.shulkers.getValue() > 0 && n >= this.shulkers.getValue()) {
                  this.logFinding(String.format("There are %d shulkers", new Object[]{n}));
               }

               if (this.chests.getValue() > 0 && n2 >= this.chests.getValue()) {
                  this.logFinding(String.format("There are %d chests", new Object[]{n2}));
               }

               if (this.enderChests.getValue() > 0 && n3 >= this.enderChests.getValue()) {
                  this.logFinding(String.format("There are %d ender chests", new Object[]{n3}));
               }

               if (this.skulls.getValue() > 0 && n4 >= this.skulls.getValue()) {
                  this.logFinding(String.format("There are %d skulls", new Object[]{n4}));
               }

               if (this.spawners.getValue() > 0 && n5 >= this.spawners.getValue()) {
                  this.logFinding(String.format("There are %d spawners", new Object[]{n5}));
               }

               if (this.hoppers.getValue() > 0 && n6 >= this.hoppers.getValue()) {
                  this.logFinding(String.format("There are %d hoppers", new Object[]{n6}));
               }

               if (this.dispensers.getValue() > 0 && n7 >= this.dispensers.getValue()) {
                  this.logFinding(String.format("There are %d dispensers", new Object[]{n7}));
               }

               if (this.donkeys.getValue() > 0 && n8 >= this.donkeys.getValue()) {
                  this.logFinding(String.format("There are %d donkeys", new Object[]{n8}));
               }

               if (this.llamas.getValue() > 0 && n9 >= this.llamas.getValue()) {
                  this.logFinding(String.format("There are %d llamas", new Object[]{n9}));
               }

               this.timer.reset();
               return;
            }
         }
      }
   }

   public BaseFinder() {
      super("BaseFinder", "AFK module to find bases/stashes with minimal effort", ModuleCategory.WORLD);
      this.playSoundPending = false;
      if (!file.exists()) {
         file.mkdirs();

         try {
            if (!file2.exists()) {
               file2.createNewFile();
            }
         } catch (Throwable e) {
            RusherHackClient.logger.error("Failed to create basefinder log!");
         }
      }

      this.notification.addSubSettings(new Setting[]{this.censorCoords});
      this.logger.addSubSettings(this.notification, this.sound, this.beds, this.endPortals, this.ignoreDungeonChests, this.shulkers, this.chests, this.enderChests, this.skulls, this.spawners, this.hoppers, this.dispensers, this.donkeys, this.llamas, this.chestRequired);
      this.registerSettings(new Setting[]{this.logger});
   }

   private void logFinding(String str) {
      Object[] args = new Object[]{(int)Globals.mc.player.getX(), null, null};
      args[1] = (int)Globals.mc.player.getY();
      args[2] = (int)Globals.mc.player.getZ();
      String str2 = String.format(" near X:%d, Y:%d, Z:%d", args);
      if ((Boolean)this.notification.getValue()) {
         this.sendNotification(NotificationType.INFO, str + (this.censorCoords.getValue() ? " nearby" : str2));
      }

      if ((Boolean)this.sound.getValue()) {
         this.playSoundPending = true;
      }

      Object[] args2 = new Object[]{ServerState.serverState.getServerIP(), null, null};
      args2[1] = IOUtils.LOG_DATE_FORMAT.format(Date.from(Instant.now()));
      args2[2] = str + str2;
      String str3 = String.format("[%s][%s] %s", args2);

      try {
         IOUtils.writeStringToFile(file2, str3, true, false);
      } catch (Throwable e) {
         ILogger logger2 = this.getLogger();
         logger2.error("Failed to write to log file", new Object[]{e});
      }
   }
}
