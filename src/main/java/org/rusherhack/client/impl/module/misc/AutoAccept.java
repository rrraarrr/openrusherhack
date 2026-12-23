package org.rusherhack.client.impl.module.misc;
import java.util.Iterator;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.objects.PlayerRelation;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class AutoAccept extends ToggleableModule {
   private final BooleanSetting tPA = new BooleanSetting("TPA", true);
   private final BooleanSetting friends = new BooleanSetting("Friends", true);
   private final BooleanSetting deny = new BooleanSetting("Deny", true);
   private final BooleanSetting duels = new BooleanSetting("Duels", true);

   public AutoAccept() {
      super("AutoAccept", "Automatically accept tpa requests and duel requests", ModuleCategory.MISC);
      this.registerSettings(this.deny, this.friends, this.tPA, this.duels);
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundSystemChatPacket) {
         String name = ((ClientboundSystemChatPacket)packet).content().getString();
         if ((Boolean)this.friends.getValue()) {
            boolean flag = false;
            Iterator it = RusherHackClient.rusherHackClient.getRelationManager().getFriends().iterator();

            boolean flag2;
            while (true) {
               if (it.hasNext()) {
                  PlayerRelation playerRelation = (PlayerRelation)it.next();
                  if (!name.contains(playerRelation.username())) {
                     continue;
                  }

                  boolean flag3;
                  flag2 = flag3 = true;
                  break;
               }

               flag2 = flag;
               break;
            }

            if (!flag2) {
               return;
            }
         }

         if ((Boolean)this.tPA.getValue() && name.contains("has requested to teleport")) {
            Globals.mc.player.connection.sendCommand(this.deny.getValue() ? "tpdeny" : "tpaccept");
            return;
         }

         if ((Boolean)this.duels.getValue() && name.contains("Duel request received from")) {
            int n = name.lastIndexOf(" ");
            int n2 = 1;
            int n3 = n + 1;
            n2 = name.length();
            int n4;
            if (name.charAt(n2 - 1) == 46) {
               n4 = name.length();
               n4 -= 1;
            } else {
               n4 = name.length();
            }

            String str = name.substring(n3, n4);
            ClientPacketListener clientPacketListener = Globals.mc.player.connection;
            String str2;
            String str3;
            if ((Boolean)this.deny.getValue()) {
               str2 = " deny ";
               str3 = str;
            } else {
               str2 = " accept ";
               str3 = str;
            }

            String str4 = str3;
            String str5 = str2;
            clientPacketListener.sendCommand("duel" + str5 + str4);
         }
      }
   }
}
