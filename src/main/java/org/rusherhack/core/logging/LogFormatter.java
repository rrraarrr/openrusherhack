package org.rusherhack.core.logging;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

public final class LogFormatter extends Formatter {
   public static LogFormatter INSTANCE = new LogFormatter();

   @Override
   public String format(LogRecord logRecord) {
      String str = this.formatMessage(logRecord);
      String str2 = "";
      if (logRecord.getThrown() != null) {
         StringWriter stringWriter = new StringWriter();
         PrintWriter printWriter = new PrintWriter(stringWriter);
         printWriter.println();
         logRecord.getThrown().printStackTrace(printWriter);
         printWriter.close();
         str2 = stringWriter.toString();
      }

      Object[] args = new Object[]{str, null};
      args[1] = str2;
      return String.format("%s%s", args);
   }

   @Override
   public String formatMessage(LogRecord logRecord) {
      return super.formatMessage(logRecord);
   }
}
