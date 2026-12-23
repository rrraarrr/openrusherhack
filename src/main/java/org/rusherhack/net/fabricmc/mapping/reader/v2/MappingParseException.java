package org.rusherhack.net.fabricmc.mapping.reader.v2;

public final class MappingParseException extends RuntimeException {
   MappingParseException(String message) {
      super(message);
   }

   MappingParseException(String message, Throwable cause) {
      super(message, cause);
   }
}
