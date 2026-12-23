package org.rusherhack.client.impl.events.game;

import net.minecraft.world.entity.player.Player;
import org.rusherhack.core.event.type.Event;

public final class EventPlayerRespawn extends Event {
   private final Player player;

   public Player getPlayer() {
      return this.player;
   }

   public EventPlayerRespawn(Player player2) {
      this.player = player2;
   }

   public int getEntityId() {
      return this.player.getId();
   }
}
