package org.rusherhack.client.api.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.serialize.ISerializable;
import org.rusherhack.core.serialize.TextSerializable;
import org.rusherhack.core.utils.IOUtils;

public final class TextConfiguration extends Configuration {
   private boolean allowNewLines = false;

   public TextConfiguration allowNewLines() {
      this.allowNewLines = true;
      return this;
   }

   @Override
   public void write(ISerializable<?> serializable) {
      Object obj = null;
      if (serializable instanceof TextSerializable textSerializable) {
         File file;
         if (!(file = this.getFile()).exists()) {
            file.getParentFile().mkdirs();
         }

         File file2;
         if ((file2 = this.createTempFile()) == null) {
            this.logger.error("Could not create temp file for " + file.getName());
            return;
         }

         try {
            FileWriter fileWriter = new FileWriter(file2, false);

            try {
               fileWriter.write((String)textSerializable.serialize());
               fileWriter.flush();
            } catch (Throwable e) {
               Throwable t;
               label40: {
                  try {
                     fileWriter.close();
                  } catch (Throwable e2) {
                     t = e2;
                     break label40;
                  }

                  t = e;
                  if (obj == null) {
                     throw e;
                  }
               }

               Throwable t2 = t;
               e.addSuppressed(t2);
               throw e;
            }

            fileWriter.close();
         } catch (Exception e3) {
            ILogger logger = this.logger;
            Object[] args = new Object[]{file.getName(), null};
            args[1] = e3;
            logger.error("Failed to write temp config file: {0}", args);
            return;
         }

         try {
            try {
               Path path = file2.toPath();
               Path path2 = file.toPath();
               CopyOption[] copyOptions = new CopyOption[]{StandardCopyOption.ATOMIC_MOVE, null};
               copyOptions[1] = StandardCopyOption.REPLACE_EXISTING;
               Files.move(path, path2, copyOptions);
            } catch (AtomicMoveNotSupportedException e4) {
               Path path3 = file2.toPath();
               Path path4 = file.toPath();
               Files.move(path3, path4, new CopyOption[]{StandardCopyOption.REPLACE_EXISTING});
            }
         } catch (Exception e5) {
            ILogger logger2 = this.logger;
            Object[] args2 = new Object[]{file.getName(), null};
            args2[1] = e5;
            logger2.error("Failed to write config file: {0}", args2);
         }

         file2.delete();
      }
   }

   public TextConfiguration(String str, File file) {
      super(str, file);
   }

   public static TextConfiguration createConfiguration(String str) {
      return new TextConfiguration(str, new File(Configuration.CONFIG_DIRECTORY.toFile(), str + ".txt"));
   }

   public TextConfiguration(File file) {
      super(file);
   }

   @Override
   public void read(ISerializable<?> serializable) {
      if (serializable instanceof TextSerializable textSerializable) {
         File file;
         if (!(file = this.getFile()).exists()) {
            this.write(serializable);
         }

         try {
            try (FileInputStream fileInputStream = new FileInputStream(file)) {
               textSerializable.deserialize(IOUtils.toString(fileInputStream, this.allowNewLines));
            }

            return;
         } catch (Exception e) {
            ILogger logger = super.logger;
            Object[] args = new Object[]{file.getName(), null};
            args[1] = e;
            logger.error("Failed to read configuration from file: {0}", args);
         }
      }
   }

   public static TextConfiguration createConfiguration(String str, String str2) {
      return new TextConfiguration(str + "/" + str2, new File(Configuration.CONFIG_DIRECTORY.resolve(str).toFile(), str2 + ".txt"));
   }
}
