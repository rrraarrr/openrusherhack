package org.rusherhack.client.impl.events.game;

import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.rusherhack.core.event.type.Event;

public final class EventPlayerSkin extends Event {
   private final PlayerInfo playerInfo;
   private PlayerSkin playerSkin;
   private final AbstractClientPlayer abstractClientPlayer;
   private boolean modified = false;

   public EventPlayerSkin(PlayerSkin playerSkin2, AbstractClientPlayer abstractClientPlayer2, PlayerInfo playerInfo2) {
      this.playerSkin = playerSkin2;
      this.abstractClientPlayer = abstractClientPlayer2;
      this.playerInfo = playerInfo2;
   }

   public void setPlayerSkin(PlayerSkin playerSkin2) {
      this.playerSkin = playerSkin2;
      this.modified = true;
   }

   public boolean isModified() {
      return this.modified;
   }

   public PlayerInfo getPlayerInfo() {
      return this.playerInfo;
   }

   public PlayerSkin getPlayerSkin() {
      return this.playerSkin;
   }

   public AbstractClientPlayer getAbstractClientPlayer() {
      return this.abstractClientPlayer;
   }
}
