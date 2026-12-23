package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.gui.console.ConsoleWindow;
import org.rusherhack.client.impl.manager.PacketRegistry;
import org.rusherhack.client.impl.setting.PacketLoggerCategoryToggle;
import org.rusherhack.client.impl.setting.PacketLoggerIncomingGroupToggle;
import org.rusherhack.client.impl.setting.PacketLoggerOutgoingGroupToggle;
import org.rusherhack.client.impl.setting.PacketLoggerToggleAllSetting;
import org.rusherhack.client.impl.util.PacketFileLogger;
import org.rusherhack.client.impl.module.render.Search;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map.Entry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import org.rusherhack.client.MappingsHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.logging.Logger;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;

public final class PacketLogger extends ToggleableModule {
   private final BooleanSetting clientbound = new BooleanSetting("Clientbound", false);
   private final BooleanSetting serverbound = new BooleanSetting("Serverbound", false);
   private final BooleanSetting booleanSetting;
   private final BooleanSetting fileOutput;
   private final StringSetting search = new StringSetting("Search", "");
   private final StringSetting search2 = new StringSetting("Search", "");
   private final BooleanSetting booleanSetting2;
   public final HashMap<PacketType<?>, BooleanSetting> packetTypeMap;
   private final BooleanSetting verbose = new BooleanSetting("Verbose", true);
   public static PacketLogger INSTANCE;
   public final HashMap<PacketType<?>, BooleanSetting> packetTypeMap2;
   private final BooleanSetting chatOutput = new BooleanSetting("ChatOutput", true);
   private Logger logger;

   @Override
   public void onEnable() {
      if ((Boolean)this.fileOutput.getValue()) {
         this.logger = new PacketFileLogger();
      }
   }

   @Subscribe(priority = -10001, ignoreCancelled = true)
   private void onPacketSend(EventPacket$Send send) {
      this.logOutgoingPacket(send.getPacket());
   }

   private void logMessage(String str) {
      MutableComponent component = Component.literal(str);
      if ((Boolean)this.chatOutput.getValue()) {
         RusherHackClient.rusherHackClient.getNotificationManager().queueChatNotification(component, RusherHackAPI.colors().primaryColor().getRealValue().getRGB(), Style.EMPTY, -5128, false);
      }

      ConsoleWindow.INSTANCE.getConsoleLogView().add(component, -1);
      if ((Boolean)this.fileOutput.getValue() && this.logger != null) {
         this.logger.info(str);
      }
   }

   @Override
   public boolean isListening() {
      if (super.isListening() && !Globals.mc.isLocalServer()) {
         return true;
      } else {
         return false;
      }
   }

   @Subscribe(priority = -1000, ignoreCancelled = true)
   private void onPacketReceive(EventPacket$Receive receive) {
      if ((Boolean)this.clientbound.getValue()) {
         Packet packet = receive.getPacket();
         if (this.packetTypeMap.containsKey(packet.type())) {
            if ((Boolean)this.packetTypeMap.get(packet.type()).getValue()) {
               String str = PacketRegistry.formatPacket(packet, (Boolean)this.verbose.getValue());
               this.logMessage(str);
            }
         }
      }
   }

   public void logOutgoingPacket(Packet<?> packet) {
      if ((Boolean)this.serverbound.getValue() && this.isListening()) {
         if (this.packetTypeMap2.containsKey(packet.type())) {
            if ((Boolean)this.packetTypeMap2.get(packet.type()).getValue()) {
               String str = PacketRegistry.formatPacket(packet, (Boolean)this.verbose.getValue());
               this.logMessage(str);
            }
         }
      }
   }

   public PacketLogger() {
      super("PacketLogger", "Logs incoming and outgoing packets", ModuleCategory.PLAYER);
      this.fileOutput = new BooleanSetting("FileOutput", false).onChange(a -> {
         if (this.isToggled()) {
            this.logger = new PacketFileLogger();
         }
      });
      this.booleanSetting = new PacketLoggerOutgoingGroupToggle(this, "Toggle All", false);
      this.booleanSetting2 = new PacketLoggerToggleAllSetting(this, "Toggle All", false);
      this.packetTypeMap = new HashMap<>();
      this.packetTypeMap2 = new HashMap<>();
      this.logger = null;
      INSTANCE = this;
      this.registerSettings(this.verbose, this.chatOutput, this.fileOutput);

      for (Iterator it = PacketRegistry.SERVERBOUND_PACKETS.entrySet().iterator(); it.hasNext(); ) {
         Entry entry;
         PacketType packetType = (PacketType)(entry = (Entry)it.next()).getKey();
         String str = packetType.id().getPath();
         PacketLoggerCategoryToggle packetLoggerCategoryToggle = new PacketLoggerCategoryToggle(this, str, true, entry);
         packetLoggerCategoryToggle.setVisibility(() -> packetLoggerCategoryToggle.getDisplayName().toLowerCase().contains(((String)this.search.getValue()).toLowerCase()));
         this.packetTypeMap.put(packetType, packetLoggerCategoryToggle);
         this.clientbound.addSubSettings(new Setting[]{packetLoggerCategoryToggle});
      }

      for (Iterator it2 = PacketRegistry.CLIENTBOUND_PACKETS.entrySet().iterator(); it2.hasNext(); ) {
         Entry entry2;
         PacketType packetType2 = (PacketType)(entry2 = (Entry)it2.next()).getKey();
         String str2 = packetType2.id().getPath();
         PacketLoggerIncomingGroupToggle packetLoggerIncomingGroupToggle = new PacketLoggerIncomingGroupToggle(this, str2, true, entry2);
         packetLoggerIncomingGroupToggle.setVisibility(() -> packetLoggerIncomingGroupToggle.getDisplayName().toLowerCase().contains(((String)this.search2.getValue()).toLowerCase()));
         this.packetTypeMap2.put(packetType2, packetLoggerIncomingGroupToggle);
         this.serverbound.addSubSettings(new Setting[]{packetLoggerIncomingGroupToggle});
      }

      MappingsHelper.onLoaded(() -> {
         this.clientbound.getSubSettings().sort(Comparator.comparing(Setting::getDisplayName));
         this.serverbound.getSubSettings().sort(Comparator.comparing(Setting::getDisplayName));
      });
      this.search.setParent(this.clientbound);
      this.booleanSetting.setParent(this.clientbound);
      this.search2.setParent(this.serverbound);
      this.booleanSetting2.setParent(this.serverbound);
      this.search.setShouldSerialize(false);
      this.booleanSetting.setShouldSerialize(false);
      this.search2.setShouldSerialize(false);
      this.booleanSetting2.setShouldSerialize(false);
      this.clientbound.getSubSettings().add(0, this.booleanSetting);
      this.clientbound.getSubSettings().add(0, this.search);
      this.serverbound.getSubSettings().add(0, this.booleanSetting2);
      this.serverbound.getSubSettings().add(0, this.search2);
      this.registerSettings(this.clientbound, this.serverbound);
   }
}
