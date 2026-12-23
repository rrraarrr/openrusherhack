package org.rusherhack.client;

import org.rusherhack.core.logging.ILog;
import org.rusherhack.core.logging.ILogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LoggerWrapper implements ILog {
   private Logger logger;
   private final org.rusherhack.core.logging.Logger coreLogger;

   @Override
   public void error(String str) {
      this.logger.error(str);
   }

   public LoggerWrapper(org.rusherhack.core.logging.Logger logger2) {
      this.coreLogger = logger2;
      RusherHackImpl.execMain(() -> this.logger = LoggerFactory.getLogger(logger2.getName()));
   }

   @Override
   public void debug(String str) {
      this.logger.debug(str);
   }

   @Override
   public void info(String str) {
      this.logger.info(str);
   }

   public ILogger getParent() {
      return this.coreLogger.getParent();
   }

   @Override
   public void warn(String str) {
      this.logger.warn(str);
   }
}
