package org.rusherhack.client.impl.module.player;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;

public final class PortalGodMode extends ToggleableModule {
   private ServerboundAcceptTeleportationPacket serverboundAcceptTeleportationPacket;

   @Subscribe
   private void onQuit(EventQuit event) {
      this.serverboundAcceptTeleportationPacket = null;
   }

   public PortalGodMode() {
      super("PortalGodMode", "Go into god mode when you enter a portal", ModuleCategory.PLAYER);
   }

   @Subscribe
   private void onMove(EventMove event) {
      if (this.serverboundAcceptTeleportationPacket != null) {
         event.setCancelled(true);
      }
   }

   @Override
   public void onEnable() {
      this.sendNotification(NotificationType.WARNING, "You should only enable this module when you need it!");
   }

   @Override
   public void onDisable() {
      if (Globals.mc.level != null && !Globals.mc.isLocalServer() && this.serverboundAcceptTeleportationPacket != null) {
         Globals.mc.player.connection.send(this.serverboundAcceptTeleportationPacket);
      }

      this.serverboundAcceptTeleportationPacket = null;
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      Packet packet;
      if ((packet = send.getPacket()) instanceof ServerboundAcceptTeleportationPacket) {
         ServerboundAcceptTeleportationPacket packet2 = (ServerboundAcceptTeleportationPacket)packet;
         if (Globals.mc.player.isAlive()) {
            this.serverboundAcceptTeleportationPacket = packet2;
            send.setCancelled(true);
            this.sendNotification(NotificationType.WARNING, "You should now be in godmode, disable this module to return to normal!");
         }
      }
   }
}
