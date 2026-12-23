package org.rusherhack.net.fabricmc.mapping.reader.v2;

import java.util.List;
import java.util.Map;

public interface TinyMetadata {
   int getMajorVersion();

   int getMinorVersion();

   List<String> getNamespaces();

   Map<String, String> getProperties();

   default int index(String namespace) {
      return this.getNamespaces().indexOf(namespace);
   }
}
