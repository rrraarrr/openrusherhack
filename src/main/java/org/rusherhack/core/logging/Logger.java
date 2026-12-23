package org.rusherhack.core.logging;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.rusherhack.core.logging.output.FileOutput;

public abstract class Logger implements ILogger {
   public final List<ILog> outputs = new ArrayList<>();
   private final String name;
   private final ILogger parent;

   @Override
   public ILogger getParent() {
      return this.parent;
   }

   @Override
   public void info(String str) {
      if (this.parent != null) {
         ILogger logger = this.parent;
         Object[] args = new Object[]{this.getName(), null};
         args[1] = str;
         logger.info(String.format("[%s] %s", args));
      } else {
         this.outputs.forEach(a -> {
            ILog log = a;
            log.info(str);
         });
      }
   }

   public Logger(String str, ILogger logger, Path path) {
      this.name = str;
      this.parent = logger;
      if (path != null) {
         this.outputs.add(new FileOutput(path));
      }
   }

   @Deprecated
   public void log(String str) {
   }

   @Override
   public void debug(String str) {
      if (this.parent != null) {
         ILogger logger = this.parent;
         Object[] args = new Object[]{this.getName(), null};
         args[1] = str;
         logger.debug(String.format("[%s] %s", args));
      } else {
         this.outputs.forEach(a -> {
            ILog log = a;
            log.debug(str);
         });
      }
   }

   @Override
   public void warn(String str) {
      if (this.parent != null) {
         ILogger logger = this.parent;
         Object[] args = new Object[]{this.getName(), null};
         args[1] = str;
         logger.warn(String.format("[%s] %s", args));
      } else {
         this.outputs.forEach(a -> {
            ILog log = a;
            log.warn(str);
         });
      }
   }

   public Logger(String str) {
      this(str, (Path)null);
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public void error(String str) {
      if (this.parent != null) {
         ILogger logger = this.parent;
         Object[] args = new Object[]{this.getName(), null};
         args[1] = str;
         logger.error(String.format("[%s] %s", args));
      } else {
         this.outputs.forEach(a -> {
            ILog log = a;
            log.error(str);
         });
      }
   }

   public Logger(String str, ILogger logger) {
      this(str, logger, null);
   }

   public Logger(String str, Path path) {
      this(str, null, path);
   }
}
