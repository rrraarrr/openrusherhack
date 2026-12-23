package org.rusherhack.client.api.system;

import java.util.Collection;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.Input;

public interface IServerState {
   float getPing();

   int getPlayerSlot();

   default float getTPS() {
      return this.getTPS(true);
   }

   float getPlayerPitch();

   float getPlayerYaw();

   Collection<PlayerInfo> getOnlinePlayers();

   long getLastUpdate();

   float getTPS(boolean flag);

   double getPlayerY();

   Input getInput();

   boolean isPlayerSprinting();

   double getPlayerX();

   double getPlayerZ();

   String getServerIP();

   boolean isPlayerSneaking();
}
