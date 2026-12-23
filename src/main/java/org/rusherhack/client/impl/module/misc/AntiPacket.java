package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.manager.PacketRegistry;
import org.rusherhack.client.impl.setting.AntiPacketIncomingAllToggle;
import org.rusherhack.client.impl.setting.AntiPacketIncomingToggle;
import org.rusherhack.client.impl.setting.AntiPacketOutgoingAllToggle;
import org.rusherhack.client.impl.setting.AntiPacketOutgoingToggle;
import org.rusherhack.client.impl.module.render.Search;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map.Entry;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import org.rusherhack.client.MappingsHelper;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;

public final class AntiPacket extends ToggleableModule {
   private final BooleanSetting debug = new BooleanSetting("Debug", false);
   public final HashMap<PacketType<?>, BooleanSetting> packetTypeMap;
   private final BooleanSetting serverbound = new BooleanSetting("Serverbound", false);
   private final BooleanSetting booleanSetting;
   public final HashMap<PacketType<?>, BooleanSetting> packetTypeMap2;
   private final BooleanSetting clientbound = new BooleanSetting("Clientbound", false);
   public static AntiPacket INSTANCE;
   private final BooleanSetting booleanSetting2;
   private final StringSetting search = new StringSetting("Search", "");
   private final StringSetting search2 = new StringSetting("Search", "");

   public AntiPacket() {
      super("AntiPacket", "Allows you to cancel certain packets", ModuleCategory.MISC);
      this.booleanSetting2 = new AntiPacketOutgoingAllToggle(this, "Toggle All", false);
      this.booleanSetting = new AntiPacketIncomingAllToggle(this, "Toggle All", false);
      this.packetTypeMap2 = new HashMap<>();
      this.packetTypeMap = new HashMap<>();
      INSTANCE = this;
      this.search2.setParent(this.clientbound);
      this.booleanSetting2.setParent(this.clientbound);
      this.search.setParent(this.serverbound);
      this.booleanSetting.setParent(this.serverbound);
      this.search2.setShouldSerialize(false);
      this.booleanSetting2.setShouldSerialize(false);
      this.search.setShouldSerialize(false);
      this.booleanSetting.setShouldSerialize(false);
      this.clientbound.getSubSettings().add(0, this.booleanSetting2);
      this.clientbound.getSubSettings().add(0, this.search2);
      this.serverbound.getSubSettings().add(0, this.booleanSetting);
      this.serverbound.getSubSettings().add(0, this.search);
      this.registerSettings(new Setting[]{this.debug});

      for (Iterator it = PacketRegistry.SERVERBOUND_PACKETS.entrySet().iterator(); it.hasNext(); ) {
         Entry entry;
         PacketType packetType = (PacketType)(entry = (Entry)it.next()).getKey();
         AntiPacketOutgoingToggle antiPacketOutgoingToggle = new AntiPacketOutgoingToggle(this, packetType.id().getPath(), false, entry);
         antiPacketOutgoingToggle.setVisibility(() -> antiPacketOutgoingToggle.getDisplayName().toLowerCase().contains(((String)this.search2.getValue()).toLowerCase()));
         this.packetTypeMap2.put(packetType, antiPacketOutgoingToggle);
         this.clientbound.addSubSettings(new Setting[]{antiPacketOutgoingToggle});
      }

      for (Iterator it2 = PacketRegistry.CLIENTBOUND_PACKETS.entrySet().iterator(); it2.hasNext(); ) {
         Entry entry2;
         PacketType packetType2 = (PacketType)(entry2 = (Entry)it2.next()).getKey();
         AntiPacketIncomingToggle antiPacketIncomingToggle = new AntiPacketIncomingToggle(this, packetType2.id().getPath(), false, entry2);
         antiPacketIncomingToggle.setVisibility(() -> antiPacketIncomingToggle.getDisplayName().toLowerCase().contains(((String)this.search.getValue()).toLowerCase()));
         this.packetTypeMap.put(packetType2, antiPacketIncomingToggle);
         this.serverbound.addSubSettings(new Setting[]{antiPacketIncomingToggle});
      }

      MappingsHelper.onLoaded(() -> {
         this.clientbound.getSubSettings().sort(Comparator.comparing(Setting::getDisplayName));
         this.serverbound.getSubSettings().sort(Comparator.comparing(Setting::getDisplayName));
      });
      this.registerSettings(this.clientbound, this.serverbound);
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      if ((Boolean)this.serverbound.getValue()) {
         Packet packet = send.getPacket();
         if (this.packetTypeMap.containsKey(packet.type())) {
            if ((Boolean)this.packetTypeMap.get(packet.type()).getValue()) {
               if ((Boolean)this.debug.getValue()) {
                  ChatUtils.print("Cancelled " + packet.type().id());
               }

               send.setCancelled(true);
            }
         }
      }
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      if ((Boolean)this.clientbound.getValue()) {
         Packet packet = receive.getPacket();
         if (this.packetTypeMap2.containsKey(packet.type())) {
            if ((Boolean)this.packetTypeMap2.get(packet.type()).getValue()) {
               if ((Boolean)this.debug.getValue()) {
                  ChatUtils.print("Cancelled " + packet.type().id());
               }

               receive.setCancelled(true);
            }
         }
      }
   }
}
