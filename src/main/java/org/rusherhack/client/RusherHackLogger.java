package org.rusherhack.client;

import java.nio.file.Path;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.logging.Logger;

public final class RusherHackLogger extends Logger {
   public RusherHackLogger(String str, ILogger logger, Path path) {
      super(str, logger, path);
      if (logger == null) {
         super.outputs.add(new LoggerWrapper(this));
         super.outputs.add(new RusherHackLogSink());
      }
   }
}
