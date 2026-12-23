package org.rusherhack.client.api.events.network;

import net.minecraft.network.protocol.Packet;

public final class EventPacket$Receive extends EventPacket {
   public EventPacket$Receive(Packet<?> packet) {
      super(packet);
   }
}
