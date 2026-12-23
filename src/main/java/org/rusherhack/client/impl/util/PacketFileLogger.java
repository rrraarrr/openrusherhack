package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.module.player.PacketLogger;

import java.text.SimpleDateFormat;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.core.logging.Logger;

public final class PacketFileLogger extends Logger {
   public static final SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm:ss.SSS");

   public PacketFileLogger() {
      super("PacketLogger");
      super.outputs.add(new PacketLogWriter(this, RusherHackClient.file2.toPath().resolve("logs").resolve("packetlogger")));
   }
}
