package org.rusherhack.client.impl.module.world;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class NoMineAnimation extends ToggleableModule {
   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      Packet packet;
      ServerboundPlayerActionPacket packet2;
      if ((packet = send.getPacket()) instanceof ServerboundPlayerActionPacket
         && (packet2 = (ServerboundPlayerActionPacket)packet).getAction() == Action.START_DESTROY_BLOCK) {
         Globals.mc.player.connection.send(new ServerboundPlayerActionPacket(Action.ABORT_DESTROY_BLOCK, packet2.getPos(), packet2.getDirection()));
      }
   }

   public NoMineAnimation() {
      super("NoMineAnimation", "Hides your block mining progress for other players", ModuleCategory.WORLD);
   }
}
