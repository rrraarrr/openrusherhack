package org.rusherhack.client.api.config;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.core.interfaces.INamed;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.serialize.ISerializable;

public abstract class Configuration implements INamed {
   private final String name;
   public final ILogger logger;
   public static final Path CONFIG_DIRECTORY = RusherHackAPI.getConfigPath();
   public int loadPriority;
   private final File file;

   public int getLoadPriority() {
      return this.loadPriority;
   }

   public void setLoadPriority(int n) {
      this.loadPriority = n;
   }

   public File createTempFile() {
      Object obj = null;

      try {
         Path path = RusherHackAPI.getPath().resolve("temp");
         path.toFile().mkdirs();
         File file2;
         (file2 = Files.createTempFile(path, null, ".tmp", new FileAttribute[0]).toFile()).deleteOnExit();
         return file2;
      } catch (Exception e) {
         this.logger.warn("Failed to create temp config file", new Object[]{e});
         if (obj != null) {
         }

         return null;
      }
   }

   public Configuration(File file2) {
      this(file2.getName().split("\\.")[0], file2);
   }

   @Override
   public String getName() {
      return this.name;
   }

   public abstract void write(ISerializable<?> serializable);

   public File getFile() {
      return this.file;
   }

   public abstract void read(ISerializable<?> serializable);

   public Configuration(String str, File file2) {
      this.name = str;
      this.file = file2;
      this.logger = RusherHackAPI.createLogger("Config/" + str);
   }
}
