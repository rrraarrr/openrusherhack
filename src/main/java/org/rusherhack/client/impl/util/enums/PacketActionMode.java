package org.rusherhack.client.impl.util.enums;

public enum PacketActionMode {
   NORMAL,
   PACKET;

   private static final PacketActionMode[] $VALUES = $values();

   private static PacketActionMode[] $values() {
      PacketActionMode[] packetActionModes = new PacketActionMode[]{NORMAL, null};
      packetActionModes[1] = PACKET;
      return packetActionModes;
   }

   static {
   }
}
