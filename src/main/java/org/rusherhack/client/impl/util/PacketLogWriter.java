package org.rusherhack.client.impl.util;

import java.nio.file.Path;
import java.text.SimpleDateFormat;
import org.rusherhack.core.logging.output.FileOutput;

public final class PacketLogWriter extends FileOutput {
   public PacketLogWriter(PacketFileLogger packetFileLogger, Path path) {
      super(path);
   }

   @Override
   public SimpleDateFormat getTimestampFormat() {
      return PacketFileLogger.simpleDateFormat;
   }
}
