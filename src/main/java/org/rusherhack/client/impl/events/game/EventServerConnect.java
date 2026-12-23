package org.rusherhack.client.impl.events.game;

import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import org.rusherhack.core.event.type.Event;

public final class EventServerConnect extends Event {
   private final ServerAddress serverAddress;
   private final ServerData serverData;

   public ServerData getServerData() {
      return this.serverData;
   }

   public EventServerConnect(ServerAddress serverAddress2, ServerData serverData2) {
      this.serverAddress = serverAddress2;
      this.serverData = serverData2;
   }

   public ServerAddress getServerAddress() {
      return this.serverAddress;
   }
}
