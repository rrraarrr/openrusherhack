package org.rusherhack.core.logging;

import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.LogRecord;

public interface ILog {
   String SEPARATOR = "--------------------------------------------------------------";

   default void info(String str, Object... args) {
      LogRecord logRecord = createLogRecord(Level.INFO, str, args);
      this.info(LogFormatter.INSTANCE.format(logRecord));
   }

   void debug(String str);

   void info(String str);

   void warn(String str);

   @Deprecated
   default void debug(String str, boolean flag) {
      if (flag) {
         this.debug("--------------------------------------------------------------");
         this.debug(str);
         this.debug("--------------------------------------------------------------");
      } else {
         this.debug(str);
      }
   }

   private static LogRecord createLogRecord(Level level, String str, Object... args) {
      Object[] args2 = args;
      LogRecord logRecord = new LogRecord(level, str);
      if (args2.length > 0) {
         int n = args2.length;
         if (args2[n - 1] instanceof Throwable) {
            int n2 = args2.length;
            logRecord.setThrown((Throwable)args2[n2 - 1]);
            n2 = args2.length;
            int n3 = n2 - 1;
            byte b = 0;
            args2 = Arrays.copyOfRange(args2, b, n3);
         }
      }

      logRecord.setParameters(args2);
      return logRecord;
   }

   default void debug(String str, Object... args) {
      LogRecord logRecord = createLogRecord(Level.FINE, str, args);
      this.debug(LogFormatter.INSTANCE.format(logRecord));
   }

   default void error(String str, Object... args) {
      LogRecord logRecord = createLogRecord(Level.SEVERE, str, args);
      this.error(LogFormatter.INSTANCE.format(logRecord));
   }

   @Deprecated
   default void info(String str, boolean flag) {
      if (flag) {
         this.info("--------------------------------------------------------------");
         this.info(str);
         this.info("--------------------------------------------------------------");
      } else {
         this.info(str);
      }
   }

   @Deprecated
   default void warn(String str, boolean flag) {
      if (flag) {
         this.warn("--------------------------------------------------------------");
         this.warn(str);
         this.warn("--------------------------------------------------------------");
      } else {
         this.warn(str);
      }
   }

   @Deprecated
   default void error(String str, boolean flag) {
      if (flag) {
         this.error("--------------------------------------------------------------");
         this.error(str);
         this.error("--------------------------------------------------------------");
      } else {
         this.error(str);
      }
   }

   default void warn(String str, Object... args) {
      LogRecord logRecord = createLogRecord(Level.WARNING, str, args);
      this.warn(LogFormatter.INSTANCE.format(logRecord));
   }

   void error(String str);
}
