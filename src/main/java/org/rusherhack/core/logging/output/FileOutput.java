package org.rusherhack.core.logging.output;

import java.io.File;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import org.rusherhack.core.logging.ILog;
import org.rusherhack.core.utils.IOUtils;

public class FileOutput implements ILog {
   public static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
   private File file = null;
   private static final long j = 5L;

   public FileOutput(Path path) {
      this.initLogFile(path);
   }

   @Override
   public void debug(String str) {
      this.writeLine("DEBUG", str);
   }

   @Override
   public void error(String str) {
      this.writeLine("ERROR", str);
   }

   private void writeLine(String str, String str2) {
      long l = 41166113093905L;
      if (this.file != null) {
         if (!this.file.exists()) {
            this.initLogFile(this.file.getParentFile().toPath());
         }

         if (str != null && !str.isEmpty()) {
            Object[] args = new Object[]{str, null};
            args[1] = str2;
            str2 = String.format("[%s] %s", args);
         }

         Date date = Date.from(Instant.now());
         long l2 = 5727445049619770283L ^ l;
         Object[] args2 = new Object[]{this.getTimestampFormat().format(date), null};
         args2[1] = str2;
         String str3 = String.format("[%s] %s", args2);

         try {
            IOUtils.writeStringToFile(this.file, str3, true, false);
         } catch (Exception e) {
            e.printStackTrace();
         }
      }
   }

   public SimpleDateFormat getTimestampFormat() {
      return DATE_FORMAT;
   }

   @Override
   public void info(String str) {
      this.writeLine("INFO", str);
   }

   public FileOutput(File file2) {
      this.file = file2;
   }

   @Override
   public void warn(String str) {
      this.writeLine("WARN", str);
   }

   private void initLogFile(Path path) {
      File file2;
      if (path != null && ((file2 = path.toFile()).exists() || file2.mkdirs())) {
         File file3;
         if ((file3 = new File(file2, "latest.log")).exists()) {
            String str = String.format("%s.log", new Object[]{file3.lastModified()});
            File file4 = new File(file2, str);
            if (file3.renameTo(file4) && IOUtils.createFile(file3)) {
               this.file = file3;
            }
         } else if (IOUtils.createFile(file3)) {
            this.file = file3;
         }

         File file5;
         if ((file5 = new File(file2, "archive")).exists() || file5.mkdirs()) {
            File[] files;
            int n = (files = file2.listFiles()).length;

            for (int i = 0; i < n; i++) {
               File file6 = files[i];
               long l = System.currentTimeMillis() - file6.lastModified();
               if (file6.getName().endsWith(".log") && l > TimeUnit.DAYS.toMillis(j)) {
                  file6.renameTo(new File(file5, file6.getName()));
               }
            }
         }
      }
   }
}
