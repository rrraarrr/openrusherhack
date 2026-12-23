package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.module.client.EntitiesModule;
import org.rusherhack.client.impl.util.CustomFakePlayer;
import org.rusherhack.client.impl.util.enums.FakePlayerMarkerMode;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.StringJoiner;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.packet.IMixinServerboundInteractPacket;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.world.EventEntity$Remove;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class FakeplayerCommand extends Command {
   public static final List<CustomFakePlayer> customFakePlayerList = new ArrayList<>();

   @CommandExecutor
   private String toggleFakePlayer() {
      long l = 17228010914277L;
      if (customFakePlayerList.isEmpty()) {
         CustomFakePlayer customFakePlayer = this.spawnFakePlayer(Optional.empty());
         long l2 = 712880996457220522L ^ l;
         return String.format("Created %s", new Object[]{customFakePlayer.getName().getString()});
      } else {
         return String.format("Deleted %s", new Object[]{this.deleteFakePlayer(Optional.empty()).getName().getString()});
      }
   }

   @CommandExecutor(subCommand = "clear")
   private String clearFakePlayers() {
      customFakePlayerList.removeIf(a -> {
         Globals.mc.level.removeEntity(a.getId(), RemovalReason.DISCARDED);
         return true;
      });
      return "Cleared FakePlayers";
   }

   @CommandExecutor(subCommand = "add")
   @CommandExecutor$Argument("name")
   private String addFakePlayer(Optional<String> opt) {
      return String.format("Created %s", new Object[]{this.spawnFakePlayer(opt).getName().getString()});
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      Packet packet;
      if ((packet = send.getPacket()) instanceof ServerboundInteractPacket) {
         ServerboundInteractPacket packet2 = (ServerboundInteractPacket)packet;
         Iterator it = customFakePlayerList.iterator();

         while (it.hasNext()) {
            if (((CustomFakePlayer)it.next()).getId() == ((IMixinServerboundInteractPacket)packet2).getEntityId()) {
               send.setCancelled(true);
               return;
            }
         }
      }
   }

   @CommandExecutor(subCommand = "list")
   private String listFakePlayers() {
      StringJoiner joiner = new StringJoiner(", ");
      Iterator it = customFakePlayerList.iterator();

      while (it.hasNext()) {
         CustomFakePlayer customFakePlayer = (CustomFakePlayer)it.next();
         joiner.add(customFakePlayer.getName().getString());
      }

      return "FakePlayers: " + joiner;
   }

   private CustomFakePlayer spawnFakePlayer(Optional<String> opt) {
      CustomFakePlayer customFakePlayer = new CustomFakePlayer(Globals.mc.player, opt.orElse("FakePlayer"));
      customFakePlayer.setId(-new Random().nextInt(2147483647));
      Globals.mc.level.addEntity(customFakePlayer);
      customFakePlayerList.add(customFakePlayer);
      return customFakePlayer;
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      customFakePlayerList.clear();
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      customFakePlayerList.forEach(
         a -> {
            if (a.invulnerableTicks > 0) {
               a.invulnerableTicks--;
            }

            if (!EntitiesModule.INSTANCE.movement.getValue().equals(FakePlayerMarkerMode.OFF)) {
               double d = a.spawnPos.x;
               double d2 = a.spawnPos.y;
               double d3 = a.spawnPos.z;
               double d4 = 0.0;
               double d5 = 0.0;
               CustomFakePlayer customFakePlayer;
               if (EntitiesModule.INSTANCE.movement.getValue().equals(FakePlayerMarkerMode.CIRCLE)) {
                  double d6;
                  d4 = Math.cos(d6 = Math.toRadians(a.tickCount / 80.0F * EntitiesModule.INSTANCE.speed.getValue() * 360.0F % 360.0F))
                     * EntitiesModule.INSTANCE.radius.getValue().floatValue();
                  d5 = Math.sin(d6) * EntitiesModule.INSTANCE.radius.getValue().floatValue();
                  customFakePlayer = a;
               } else {
                  if (EntitiesModule.INSTANCE.movement.getValue().equals(FakePlayerMarkerMode.DIRECTION)) {
                     double d7 = EntitiesModule.INSTANCE.speed.getValue() / 4.0F;
                     double d8 = Math.cos(Math.toRadians(a.getYRot() + 90.0F)) * d7;
                     double d9 = Math.sin(Math.toRadians(a.getYRot() + 90.0F)) * d7;
                     a.move(MoverType.SELF, new Vec3(d8, 0.0, d9));
                     return;
                  }

                  customFakePlayer = a;
               }

               customFakePlayer.setPos(d + d4, d2, d3 + d5);
            }
         }
      );
   }

   public FakeplayerCommand() {
      super("fakeplayer", "Spawns a fake player in the world");
      RusherHackClient.eventBus.subscribe(this);
   }

   @CommandExecutor(subCommand = {"del", "delete", "rm", "remove"})
   @CommandExecutor$Argument("name")
   private String removeFakePlayer(Optional<String> opt) {
      CustomFakePlayer customFakePlayer;
      if ((customFakePlayer = this.deleteFakePlayer(opt)) != null) {
         return String.format("Deleted %s", new Object[]{customFakePlayer.getName().getString()});
      } else {
         return String.format("Could not find %s", new Object[]{opt.orElse("any FakePlayers to remove")});
      }
   }

   @Subscribe
   private void onEntityRemove(EventEntity$Remove remove) {
      Entity entity;
      if ((Boolean)EntitiesModule.INSTANCE.damage.getValue() && (entity = remove.getEntity()) instanceof EndCrystal) {
         EndCrystal endCrystal = (EndCrystal)entity;
         double x = endCrystal.getX();
         double y = endCrystal.getY();
         double z = endCrystal.getZ();
         AABB box = new AABB(
            Mth.floor(x - 12.0 - 1.0),
            Mth.floor(y - 12.0 - 1.0),
            Mth.floor(z - 12.0 - 1.0),
            Mth.floor(x + 12.0 + 1.0),
            Mth.floor(y + 12.0 + 1.0),
            Mth.floor(z + 12.0 + 1.0)
         );
         Iterator it = customFakePlayerList.iterator();

         label29:
         while (true) {
            for (Iterator it2 = it; it2.hasNext(); it2 = it) {
               double d;
               CustomFakePlayer customFakePlayer;
               if (!(customFakePlayer = (CustomFakePlayer)it.next()).getBoundingBox().intersects(box)
                  || (d = Math.sqrt(customFakePlayer.distanceToSqr(endCrystal.position())) / 12.0) > 1.0) {
                  continue label29;
               }

               double d2 = x = customFakePlayer.getX() - x;
               double d3 = d2 * d2;
               double d4 = y = customFakePlayer.getEyeY() - y;
               double d5 = d3 + d4 * d4;
               d4 = z = customFakePlayer.getZ() - z;
               if (Math.sqrt(d5 + d4 * d4) != 0.0) {
                  double d6 = ServerExplosion.getSeenPercent(endCrystal.position(), customFakePlayer);
                  double d7;
                  double d8 = d7 = (1.0 - d) * d6;
                  float f = (int)((d8 * d8 + d7) / 2.0 * 7.0 * 12.0 + 1.0);
                  customFakePlayer.setHealth(customFakePlayer.getHealth() + customFakePlayer.getAbsorptionAmount() - f);
                  continue label29;
               }
            }

            return;
         }
      }
   }

   private CustomFakePlayer deleteFakePlayer(Optional<String> opt) {
      if (customFakePlayerList.isEmpty()) {
         return null;
      }

      CustomFakePlayer customFakePlayer = null;
      if (opt.isPresent()) {
         Iterator it = customFakePlayerList.iterator();

         while (it.hasNext()) {
            CustomFakePlayer customFakePlayer2;
            if ((customFakePlayer2 = (CustomFakePlayer)it.next()).getName().getString().equalsIgnoreCase((String)opt.get())) {
               customFakePlayer = customFakePlayer2;
               break;
            }
         }
      } else {
         customFakePlayer = customFakePlayerList.get(0);
      }

      if (customFakePlayer != null) {
         Globals.mc.level.removeEntity(customFakePlayer.getId(), RemovalReason.DISCARDED);
         customFakePlayerList.remove(customFakePlayer);
      }

      return customFakePlayer;
   }
}
