package org.rusherhack.client.impl.module.misc;
import java.awt.PopupMenu;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.TrayIcon.MessageType;
import javax.imageio.ImageIO;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventQuit$Reason;
import org.rusherhack.client.api.events.client.internal.EventNotification;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.objects.Dimension;
import org.rusherhack.client.impl.events.game.EventPlayerRespawn;
import org.rusherhack.client.impl.events.game.EventPlayerDeath;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class Notifier extends ToggleableModule {
   private final BooleanSetting inGame = new BooleanSetting("InGame", false);
   private final BooleanSetting serverMessages = new BooleanSetting("ServerMessages", true);
   private final BooleanSetting disconnect = new BooleanSetting("Disconnect", true);
   private final BooleanSetting death = new BooleanSetting("Death", true);
   private final BooleanSetting whisper = new BooleanSetting("Whisper", true);
   private final BooleanSetting totemPop = new BooleanSetting("TotemPop", true);
   private final BooleanSetting focusedCheck = new BooleanSetting("FocusedCheck", true);
   private final BooleanSetting info = new BooleanSetting("Info", true);
   private final BooleanSetting damage = new BooleanSetting("Damage", true);
   private final BooleanSetting mention = new BooleanSetting("Mention", true);
   private final BooleanSetting queue = new BooleanSetting("Queue", true);
   private static TrayIcon trayIcon = null;

   @Subscribe
   private void onPlayerDeath(EventPlayerDeath event) {
      if ((Boolean)this.death.getValue()) {
         this.sendTrayMessage("You have died");
      }
   }

   private void sendTrayMessage(String str) {
      if (trayIcon != null) {
         if (!(Boolean)this.focusedCheck.getValue() || !Globals.mc.isWindowActive()) {
            trayIcon.displayMessage("rusherhack", str, MessageType.INFO);
         }
      }
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundSetTitleTextPacket) {
         ClientboundSetTitleTextPacket packet2 = (ClientboundSetTitleTextPacket)packet;
         if ((Boolean)this.serverMessages.getValue()) {
            this.sendTrayMessage("New server message: " + packet2.text().getString());
            return;
         }
      }

      Packet packet3;
      if ((packet3 = receive.getPacket()) instanceof ClientboundSystemChatPacket) {
         String name = ((ClientboundSystemChatPacket)packet3).content().getString();
         if ((Boolean)this.queue.getValue() && Dimension.END.isLoaded() && name.contains("Connecting to the server...")) {
            this.sendTrayMessage("You have finished queueing");
            return;
         }

         if ((Boolean)this.mention.getValue()
            && name.toLowerCase().contains(Globals.mc.player.getName().getString().toLowerCase())
            && !name.contains("<" + Globals.mc.player.getName().getString() + ">")) {
            this.sendTrayMessage("You have been mentioned in chat");
            return;
         }

         if ((Boolean)this.whisper.getValue() && name.contains("whispers:") && !name.startsWith("<")) {
            this.sendTrayMessage("You have received a message");
            return;
         }

         if ((Boolean)this.serverMessages.getValue() && name.toLowerCase().startsWith("[server]")) {
            this.sendTrayMessage("New server message: " + name);
            return;
         }
      } else {
         Packet packet4;
         if ((Boolean)this.damage.getValue()
            && (packet4 = receive.getPacket()) instanceof ClientboundDamageEventPacket
            && ((ClientboundDamageEventPacket)packet4).entityId() == Globals.mc.player.getId()) {
            this.sendTrayMessage("You have taken damage");
         }
      }
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      if ((Boolean)this.disconnect.getValue() && event.getReason() == EventQuit$Reason.DISCONNECT) {
         this.sendTrayMessage("You have been disconnected from the server");
      }
   }

   @Override
   public void onDisable() {
      if (trayIcon != null) {
         try {
            SystemTray.getSystemTray().remove(trayIcon);
            return;
         } catch (Throwable e) {
            ILogger logger = this.getLogger();
            logger.error("Failed to remove tray icon", new Object[]{e});
         }
      }
   }

   @Subscribe
   private void onPlayerRespawn(EventPlayerRespawn event) {
      if ((Boolean)this.totemPop.getValue() && event.getPlayer().equals(Globals.mc.player)) {
         this.sendTrayMessage("You have popped a totem!");
      }
   }

   public Notifier() {
      super("Notifier", "Get toast notifications on your computer", ModuleCategory.MISC);
      this.addAliases(new String[]{"Notifications"});
      this.inGame.addSubSettings(new Setting[]{this.info});
      this.registerSettings(this.inGame, this.queue, this.damage, this.death, this.disconnect, this.mention, this.whisper, this.totemPop, this.focusedCheck, this.serverMessages);
   }

   @Override
   public void onEnable() {
      if (SystemTray.isSupported() && trayIcon != null) {
         try {
            SystemTray.getSystemTray().remove(trayIcon);
            SystemTray.getSystemTray().add(trayIcon);
         } catch (Throwable e) {
            ILogger logger = this.getLogger();
            logger.error("Failed to add tray icon", new Object[]{e});
            this.toggle();
         }
      } else {
         this.toggle();
         RusherHackAPI.getNotificationManager().error("Your OS does not support toast notifications");
      }
   }

   @Subscribe
   private void onNotification(EventNotification event) {
      if ((Boolean)this.inGame.getValue()) {
         if (!(Boolean)this.info.getValue() && event.getType().equals(NotificationType.INFO)) {
            return;
         }

         this.sendTrayMessage(ChatUtils.stripFormatting(event.getText().getString()));
      }
   }

   static {
      try {
         trayIcon = new TrayIcon(
            ImageIO.read(Notifier.class.getClassLoader().getResourceAsStream("rusherhack/graphics/rh-head_16x16.png")), "rusherhack", new PopupMenu()
         );
      } catch (Throwable e) {
         RusherHackClient.logger.error("Failed to setup tray icon", new Object[]{e});
      }
   }
}
