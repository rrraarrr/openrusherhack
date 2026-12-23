package org.rusherhack.client.api.events.network;

import net.minecraft.network.protocol.Packet;

public final class EventPacket$Send extends EventPacket {
   public EventPacket$Send(Packet<?> packet) {
      super(packet);
   }
}
