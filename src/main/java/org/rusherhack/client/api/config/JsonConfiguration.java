package org.rusherhack.client.api.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import org.rusherhack.core.serialize.ISerializable;
import org.rusherhack.core.serialize.JsonSerializable;

public class JsonConfiguration extends Configuration {
   public static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeNulls().create();

   public static JsonConfiguration createConfiguration(String str, String str2) {
      return new JsonConfiguration(str + "/" + str2, new File(Configuration.CONFIG_DIRECTORY.resolve(str).toFile(), str2 + ".json"));
   }

   public JsonConfiguration(String str, File file) {
      super(str, file);
   }

   public JsonConfiguration(File file) {
      super(file);
   }

   public static JsonConfiguration createConfiguration(String str) {
      return new JsonConfiguration(str, new File(Configuration.CONFIG_DIRECTORY.toFile(), str + ".json"));
   }

   @Override
   public void read(ISerializable<?> serializable) {
      if (serializable instanceof JsonSerializable js) {
         File file = this.getFile();
         if (!file.exists()) {
            this.write(serializable);
         }
         try (JsonReader reader = GSON.newJsonReader(new FileReader(file))) {
            js.deserialize(JsonParser.parseReader(reader));
         } catch (Exception e) {
            this.logger.error("Failed to read config file: {0}", new Object[]{file.getName(), e});
         }
      }
   }

   @Override
   public void write(ISerializable<?> serializable) {
      if (serializable instanceof JsonSerializable js) {
         File file = this.getFile();
         if (!file.exists()) {
            file.getParentFile().mkdirs();
         }
         File tmp = this.createTempFile();
         if (tmp == null) {
            this.logger.error("Could not create temp file for " + file.getName());
            return;
         }
         try (JsonWriter writer = GSON.newJsonWriter(new FileWriter(tmp))) {
            GSON.toJson((JsonElement)js.serialize(), writer);
         } catch (Exception e) {
            this.logger.error("Failed to write temp config file: {0}", new Object[]{file.getName(), e});
            return;
         }
         try {
            try {
               Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
               Files.move(tmp.toPath(), file.toPath(), new CopyOption[]{StandardCopyOption.REPLACE_EXISTING});
            }
         } catch (Exception e) {
            this.logger.error("Failed to write config file: {0}", new Object[]{file.getName(), e});
         }
         tmp.delete();
      }
   }
}
