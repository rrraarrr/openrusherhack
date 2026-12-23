package org.rusherhack.client.api.events.network;

import java.util.UUID;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.core.event.type.Event;

public final class EventPlayerConnection extends Event {
   private final String name;
   private final EventPlayerConnection$Action action;
   private final UUID uUID;
   @Nullable
   private final PlayerInfo playerInfo;

   public EventPlayerConnection$Action getAction() {
      return this.action;
   }

   public UUID getUUID() {
      return this.uUID;
   }

   public EventPlayerConnection(EventPlayerConnection$Action action2, UUID uuid, String str, @Nullable PlayerInfo playerInfo2) {
      this.action = action2;
      this.uUID = uuid;
      this.name = str;
      this.playerInfo = playerInfo2;
   }

   public String getName() {
      return this.name;
   }

   @Nullable
   public PlayerInfo getPlayerInfo() {
      return this.playerInfo;
   }
}
