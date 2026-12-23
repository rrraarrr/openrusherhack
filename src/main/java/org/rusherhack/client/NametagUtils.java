package org.rusherhack.client;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.world.EventEntity$Remove;
import org.rusherhack.client.impl.events.game.EventPlayerRespawn;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class NametagUtils implements Globals {
   public static final NametagUtils nametagUtils = new NametagUtils();
   private final Int2IntMap int2IntMap = new Int2IntOpenHashMap();

   @Subscribe(priority = 1000)
   private void onEntityRemove(EventEntity$Remove remove) {
      this.int2IntMap.remove(remove.getEntity().getId());
   }

   public int getTotemPops(Entity entity) {
      return this.int2IntMap.getOrDefault(entity.getId(), 0);
   }

   @Subscribe(priority = 1000)
   private void onPlayerRespawn(EventPlayerRespawn event) {
      Int2IntMap int2IntMap2 = this.int2IntMap;
      int n = event.getEntityId();
      int n2 = this.getTotemPops(event.getPlayer());
      int2IntMap2.put(n, n2 + 1);
   }

   @Subscribe(priority = 1000)
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      ClientboundEntityEventPacket packet2;
      Entity entity;
      if ((packet = receive.getPacket()) instanceof ClientboundEntityEventPacket
         && (packet2 = (ClientboundEntityEventPacket)packet).getEventId() == 35
         && (entity = packet2.getEntity(Globals.mc.level)) instanceof Player) {
         Player player = (Player)entity;
         RusherHackClient.eventBus.post(new EventPlayerRespawn(player));
      }
   }
}
