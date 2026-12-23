package org.rusherhack.client.impl.hud;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.feature.hud.TextHudElement;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class PingHud extends TextHudElement {
   private static int footerPing = -1;

   public static int getPing() {
      PlayerInfo playerInfo = Globals.mc.player.connection.getPlayerInfo(Globals.mc.player.getUUID());
      int n = 0;
      if (playerInfo != null) {
         n = playerInfo.getLatency();
      }

      if (n == 0 && footerPing != -1) {
         n = footerPing;
      }

      return n;
   }

   public PingHud() {
      super("Ping");

      this.setDescription("The latency between your game to the server");
   }

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      footerPing = -1;
   }

   @Override
   public String getText() {
      return String.valueOf(getPing());
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundTabListPacket) {
         ClientboundTabListPacket packet2;
         String str;
         String str2 = str = ChatUtils.stripFormatting((packet2 = (ClientboundTabListPacket)packet).footer().getString());
         int n = str2.lastIndexOf("— ");
         int n2 = str2.lastIndexOf(" ping");
         if (n != -1 && n2 != -1 && n2 > n) {
            String str3 = str.substring(n + 2, n2);

            try {
               footerPing = Integer.parseInt(str3);
            } catch (NumberFormatException e) {
               footerPing = -1;
            }
         } else {
            footerPing = -1;
         }
      }
   }
}
