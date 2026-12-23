package org.rusherhack.client.impl.module.world;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.PlayerNameResolver;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class CoordLogger extends ToggleableModule {
   private final BooleanSetting teleportation = new BooleanSetting("Teleportation", true);
   private final Map<Entity, Vec3> entityMap;
   private final BooleanSetting otherSounds = new BooleanSetting("OtherSounds", true);
   private final BooleanSetting entityTeleportation = new BooleanSetting("EntityTeleportation", true);
   private final BooleanSetting enderDragon = new BooleanSetting("EnderDragon", true);
   private final BooleanSetting endPortals = new BooleanSetting("EndPortals", true);
   private final BooleanSetting withers = new BooleanSetting("Withers", true);

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if ((Boolean)this.teleportation.getValue()) {
         Iterator it = WorldUtils.getEntities().iterator();

         label33:
         while (true) {
            for (Iterator it2 = it; it2.hasNext(); it2 = it) {
               Entity entity;
               if (!((entity = (Entity)it.next()) instanceof LivingEntity)) {
                  continue label33;
               }

               if (!(entity instanceof Player)) {
                  if (this.entityMap.containsKey(entity)) {
                     Vec3 vec = this.entityMap.get(entity);
                     if (Math.sqrt(entity.distanceToSqr(vec)) > 255.0) {
                        NotificationType notificationType = NotificationType.INFO;
                        Object[] args = new Object[]{entity.getName().getString(), null, null, null};
                        args[1] = entity.getX();
                        args[2] = entity.getY();
                        args[3] = entity.getZ();
                        this.sendNotification(notificationType, String.format("%s has teleported to X: %s, Y: %s, Z: %s", args));
                        this.entityMap.remove(entity);
                     } else {
                        this.entityMap.replace(entity, entity.position());
                     }
                  } else {
                     this.entityMap.put(entity, entity.position());
                  }
                  continue label33;
               }
            }

            return;
         }
      }
   }

   public CoordLogger() {
      super("CoordLogger", "Prints coords of sounds that play", ModuleCategory.WORLD);
      int n = 6;
      this.entityMap = new HashMap<>();
      Setting[] settings = new Setting[n];
      settings[0] = this.teleportation;
      settings[1] = this.entityTeleportation;
      settings[2] = this.endPortals;
      settings[3] = this.enderDragon;
      settings[4] = this.withers;
      settings[5] = this.otherSounds;
      this.registerSettings(settings);
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundSoundPacket) {
         ClientboundSoundPacket packet2 = (ClientboundSoundPacket)packet;
         String str = null;
         String str2;
         if (packet2.getSound().value() == SoundEvents.END_PORTAL_SPAWN && (Boolean)this.endPortals.getValue()) {
            Object[] args = new Object[]{packet2.getX(), null, null};
            args[1] = packet2.getY();
            args[2] = packet2.getZ();
            str2 = str = String.format("End portal was activated at X: %s, Y: %s, Z: %s", args);
         } else if (packet2.getSound().value() == SoundEvents.ENDER_DRAGON_DEATH && (Boolean)this.enderDragon.getValue()) {
            Object[] args2 = new Object[]{packet2.getX(), null, null};
            args2[1] = packet2.getY();
            args2[2] = packet2.getZ();
            str2 = str = String.format("Ender dragon was killed at X: %s, Y: %s, Z: %s", args2);
         } else if (packet2.getSound().value() == SoundEvents.WITHER_SPAWN && (Boolean)this.withers.getValue()) {
            Object[] args3 = new Object[]{packet2.getX(), null, null};
            args3[1] = packet2.getY();
            args3[2] = packet2.getZ();
            str2 = str = String.format("Wither has been spawned at X: %s, Y: %s, Z: %s", args3);
         } else {
            if (RotationHelper.distanceToPlayer(new Vec3(packet2.getX(), packet2.getY(), packet2.getZ())) > 255.0F && (Boolean)this.otherSounds.getValue()) {
               Object[] args4 = new Object[]{packet2.getX(), null, null};
               args4[1] = packet2.getY();
               args4[2] = packet2.getZ();
               str = String.format("Unknown sound at X: %s, Y: %s, Z: %s", args4);
            }

            str2 = str;
         }

         if (str2 != null) {
            this.sendNotification(NotificationType.INFO, str);
            return;
         }
      } else {
         Packet packet3;
         if ((packet3 = receive.getPacket()) instanceof ClientboundTeleportEntityPacket) {
            ClientboundTeleportEntityPacket packet4 = (ClientboundTeleportEntityPacket)packet3;
            if ((Boolean)this.entityTeleportation.getValue()) {
               Entity entity;
               if ((entity = Globals.mc.level.getEntity(packet4.id())) == null || Globals.mc.player.distanceTo(entity) < 255.0F) {
                  return;
               }

               Vec3 vec = packet4.change().position();
               if (entity instanceof Player) {
                  String name = ((Player)entity).getName().getString();
                  NotificationType notificationType = NotificationType.INFO;
                  Object[] args5 = new Object[]{name, null, null, null};
                  args5[1] = vec.x;
                  args5[2] = vec.y;
                  args5[3] = vec.z;
                  this.sendNotification(notificationType, String.format("%s teleported in the direction of X: %s, Y: %s, Z: %s", args5));
                  return;
               }

               OwnableEntity ownableEntity;
               if (entity instanceof OwnableEntity && (ownableEntity = (OwnableEntity)entity).getOwnerReference() != null) {
                  String str3 = PlayerNameResolver.resolveUsername(ownableEntity.getOwnerReference().getUUID().toString());
                  String name2 = entity.getName().getString();
                  NotificationType notificationType2 = NotificationType.INFO;
                  Object[] args6 = new Object[]{str3, null, null, null, null};
                  args6[1] = name2;
                  args6[2] = vec.x;
                  args6[3] = vec.y;
                  args6[4] = vec.z;
                  this.sendNotification(notificationType2, String.format("%s's %s teleported in the direction of X: %s, Y: %s, Z: %s", args6));
               }
            }
         }
      }
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      this.entityMap.clear();
   }
}
