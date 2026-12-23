package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.setting.GamemodeOption;
import java.util.Iterator;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Entry;
import net.minecraft.world.level.GameType;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.entity.IMixinAbstractClientPlayer;
import org.rusherhack.client.api.accessors.entity.IMixinPlayerInfo;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class Gamemode extends ToggleableModule {
   private GameType prevGameMode;
   private final EnumSetting<GamemodeOption> gamemode = new EnumSetting<>("Gamemode", GamemodeOption.CREATIVE);

   private void setClientGameMode(GameType gameType) {
      Globals.mc.gameMode.setLocalMode(gameType);
      PlayerInfo playerInfo;
      if ((playerInfo = ((IMixinAbstractClientPlayer)Globals.mc.player).invokeGetPlayerInfo()) != null) {
         ((IMixinPlayerInfo)playerInfo).invokeSetGameMode(gameType);
      }
   }

   @Override
   public String getMetadata() {
      return this.gamemode.getDisplayValue();
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      this.setClientGameMode(this.gamemode.getValue().gameType);
   }

   @Override
   public void onEnable() {
      if (Globals.mc.level != null) {
         this.prevGameMode = Globals.mc.gameMode.getPlayerMode();
      } else {
         this.toggle();
      }
   }

   public Gamemode() {
      super("Gamemode", "Change your gamemode client-side", ModuleCategory.MISC);
      this.prevGameMode = GameType.SURVIVAL;
      this.setDrawn(false);
      this.registerSettings(new Setting[]{this.gamemode});
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundPlayerInfoUpdatePacket) {
         ClientboundPlayerInfoUpdatePacket packet2;
         for (Entry entry : (packet2 = (ClientboundPlayerInfoUpdatePacket)packet).entries()) {
            Iterator it = packet2.actions().iterator();

            while (it.hasNext()) {
               if ((Action)it.next() == Action.UPDATE_GAME_MODE) {
                  this.prevGameMode = entry.gameMode();
                  return;
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      if (Globals.mc.level != null) {
         this.setClientGameMode(this.prevGameMode);
      }
   }
}
