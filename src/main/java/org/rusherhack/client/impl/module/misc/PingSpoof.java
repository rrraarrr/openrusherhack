package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.manager.PacketRegistry;
import io.netty.channel.Channel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.RejectedExecutionException;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.server.RunningOnDifferentThreadException;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.client.IMixinConnection;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class PingSpoof extends ToggleableModule {
   public final List<PacketType<?>> packetTypeList;
   private final EnumSetting<PingSpoofDelayMode> delayMode = new EnumSetting<>("DelayMode", PingSpoofDelayMode.OUT).setVisibility(() -> this.mode.getValue().equals(PingSpoofMode.DELAY));
   private final EnumSetting<PingSpoofMode> mode = new EnumSetting<>("Mode", PingSpoofMode.SPOOF);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 500, 0, 1000);
   public static PingSpoof INSTANCE;
   private boolean unusedFlag;
   private final Map<Packet<?>, Long> packetMap;
   private final Map<Packet<?>, Long> packetMap2;

   @Subscribe(priority = -1010, ignoreCancelled = true)
   private void onPacketSend(EventPacket$Send send) {
      if (this.delayMode.getValue().equals(PingSpoofDelayMode.OUT) || !this.mode.getValue().equals(PingSpoofMode.DELAY)) {
         if (Globals.mc.level != null
            && Globals.mc.player != null
            && Globals.mc.player.isAlive()
            && !Globals.mc.isLocalServer()
            && this.packetTypeList.contains(send.getPacket().type())) {
            if (this.mode.getValue().equals(PingSpoofMode.DELAY) || send.getPacket() instanceof ServerboundKeepAlivePacket) {
               this.packetMap2.put(send.getPacket(), System.currentTimeMillis());
               send.setCancelled(true);
            }
         }
      }
   }

   @Subscribe(stage = Stage.POST)
   private void onRender2D(EventRender2D event) {
      if (Globals.mc.level != null && !Globals.mc.isLocalServer()) {
         ArrayList list = new ArrayList();

         try {
            for (Entry entry : this.packetMap2.entrySet()) {
               if (System.currentTimeMillis() - (Long)entry.getValue() >= this.delay.getValue().intValue()) {
                  sendPacketImmediate((Packet<?>)entry.getKey());
                  list.add((Packet)entry.getKey());
               }
            }
         } catch (ConcurrentModificationException e) {
         }

         list.forEach(this.packetMap2::remove);
      } else {
         this.packetMap.clear();
         this.packetMap2.clear();
      }
   }

   @Subscribe(stage = Stage.PRE)
   private void onUpdate(EventUpdate event) {
   }

   @Override
   public String getMetadata() {
      return String.format("%sms", new Object[]{this.delay.getValue()});
   }

   public static void receivePacketImmediate(Packet<?> packet) {
      Packet packet2 = packet;
      Connection connection;
      if (((IMixinConnection)(connection = Globals.mc.player.connection.getConnection())).getChannel().isOpen()) {
         try {
            IMixinConnection.invokeGenericsFtw(packet2, connection.getPacketListener());
            return;
         } catch (RunningOnDifferentThreadException e) {
            return;
         } catch (RejectedExecutionException e2) {
            connection.disconnect(Component.translatable("multiplayer.disconnect.server_shutdown"));
            return;
         } catch (ClassCastException e3) {
            connection.disconnect(Component.translatable("multiplayer.disconnect.invalid_packet"));
         }
      }
   }

   public boolean shouldDelayIncoming(Packet<?> packet) {
      if (this.delayMode.getValue().equals(PingSpoofDelayMode.IN) && this.mode.getValue().equals(PingSpoofMode.DELAY)) {
         if (Globals.mc.level != null
            && Globals.mc.player != null
            && Globals.mc.player.isAlive()
            && !Globals.mc.isLocalServer()
            && this.packetTypeList.contains(packet.type())) {
            ArrayList list = new ArrayList();

            for (Entry entry : this.packetMap.entrySet()) {
               if (System.currentTimeMillis() - (Long)entry.getValue() >= this.delay.getValue().intValue()) {
                  receivePacketImmediate((Packet<?>)entry.getKey());
                  list.add((Packet)entry.getKey());
               }
            }

            list.forEach(this.packetMap::remove);
            this.packetMap.put(packet, System.currentTimeMillis());
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public void onDisable() {
      if (Globals.mc.level != null && !Globals.mc.isLocalServer()) {
         this.packetMap2.keySet().forEach(PingSpoof::sendPacketImmediate);
         this.packetMap2.clear();
      } else {
         this.packetMap2.clear();
         this.packetMap.clear();
      }
   }

   public PingSpoof() {
      super("PingSpoof", "Spoof your ping", ModuleCategory.MISC);
      this.packetMap2 = Collections.synchronizedMap(new LinkedHashMap<>());
      this.packetMap = Collections.synchronizedMap(new LinkedHashMap<>());
      this.packetTypeList = new ArrayList<>();
      this.unusedFlag = false;
      INSTANCE = this;
      this.packetTypeList.addAll(PacketRegistry.SERVERBOUND_PACKETS.keySet());
      this.packetTypeList.addAll(PacketRegistry.CLIENTBOUND_PACKETS.keySet());
      this.registerSettings(this.mode, this.delayMode, this.delay);
   }

   public static void sendPacketImmediate(Packet<?> packet) {
      Packet packet2 = packet;
      if (packet2 != null) {
         Channel channel;
         IMixinConnection connection;
         if ((channel = (connection = (IMixinConnection)Globals.mc.player.connection.getConnection()).getChannel()).eventLoop().inEventLoop()) {
            connection.invokeDoSendPacket(packet2, null, true);
         } else {
            channel.eventLoop().execute(() -> {
               IMixinConnection connection2 = connection;
               connection2.invokeDoSendPacket(packet2, null, true);
            });
         }
      }
   }
}
