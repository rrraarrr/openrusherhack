package org.rusherhack.client.api.utils;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.util.UUID;

public final class WebUtils$UUIDSerializer extends TypeAdapter<UUID> {
   public void write(JsonWriter jsonWriter, UUID uuid) throws java.io.IOException {
      jsonWriter.value(fromUUID(uuid));
   }

   public UUID read(JsonReader jsonReader) throws java.io.IOException {
      return fromString(jsonReader.nextString());
   }

   public static UUID fromString(String str) {
      return str != null && !str.equals("") ? UUID.fromString(str.replaceFirst("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5")) : null;
   }

   public static String fromUUID(UUID uuid) {
      return uuid == null ? "" : uuid.toString().replace("-", "");
   }
}
