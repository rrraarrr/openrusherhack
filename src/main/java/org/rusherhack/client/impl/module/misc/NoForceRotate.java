package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.util.enums.NoForceRotateMode;
import org.rusherhack.client.impl.util.switchmap.NoForceRotateSwitchMap;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.EnumSetting;

public final class NoForceRotate extends ToggleableModule {
   private float savedYaw;
   private float savedPitch;
   private final EnumSetting<NoForceRotateMode> mode = new EnumSetting<>("Mode", NoForceRotateMode.NORMAL);

   public NoForceRotate() {
      super("NoForceRotate", "Prevents the server from rotating you", ModuleCategory.MISC);
   }

   @Subscribe(stage = Stage.ALL)
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundPlayerPositionPacket) {
         if (Globals.mc.player != null && Globals.mc.player.tickCount >= 20) {
            switch (NoForceRotateSwitchMap.ints[receive.getStage().ordinal()]) {
               case 1:
                  this.savedYaw = Globals.mc.player.getYRot();
                  this.savedPitch = Globals.mc.player.getXRot();
                  return;
               case 2:
                  RusherHackAPI.schedule(() -> {
                     Globals.mc.player.setYRot(this.savedYaw);
                     Globals.mc.player.yRotO = this.savedYaw;
                     Globals.mc.player.setXRot(this.savedPitch);
                     Globals.mc.player.xRotO = this.savedPitch;
                  });
            }
         }
      }
   }
}
