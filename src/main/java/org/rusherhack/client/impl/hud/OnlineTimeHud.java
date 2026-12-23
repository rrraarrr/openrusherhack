package org.rusherhack.client.impl.hud;
import java.util.concurrent.TimeUnit;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.feature.hud.TextHudElement;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class OnlineTimeHud extends TextHudElement {
   private final EnumSetting<OnlineTimeHudFormat> format = new EnumSetting<>("Format", OnlineTimeHudFormat.LONG);
   private static final Timer timer = new Timer();

   private String formatDuration(long l) {
      long l2 = TimeUnit.MILLISECONDS.toHours(l);
      long l3 = l - TimeUnit.HOURS.toMillis(l2);
      long l4 = TimeUnit.MILLISECONDS.toMinutes(l3);
      long l5 = l3 - TimeUnit.MINUTES.toMillis(l4);
      long l6 = TimeUnit.MILLISECONDS.toSeconds(l5);
      switch ((OnlineTimeHudFormat)this.format.getValue()) {
         case LONG:
            boolean flag = false;
            String str = "%d hours, %d minutes, %d seconds";
            Object[] args = new Object[]{l2, null, null};
            args[1] = l4;
            args[2] = l6;
            return String.format(str, args);
         case SHORT:
            Object[] args2 = new Object[]{l2, null, null};
            args2[1] = l4;
            args2[2] = l6;
            return String.format("%02d:%02d:%02d", args2);
         default:
            throw new MatchException(null, null);
      }
   }

   public OnlineTimeHud() {
      super("OnlineTime", false);
      this.setDescription(
         "The time the player has been logged into the server in this session. Useful for determining how much time you have left online before 2b2t kicks you"
      );
      this.registerSettings(new Setting[]{this.format});
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundSystemChatPacket
         && ((ClientboundSystemChatPacket)packet).content().getString().equalsIgnoreCase("Connected to the server.")) {
         timer.reset();
      }
   }

   @Subscribe(stage = Stage.PRE)
   private void onLoadWorld(EventLoadWorld event) {
      if (Globals.mc.player == null) {
         timer.reset();
      }
   }

   @Override
   public String getText() {
      return "Online for " + (Globals.mc.player != null ? this.formatDuration(timer.getTime()) : "UNKNOWN");
   }
}
