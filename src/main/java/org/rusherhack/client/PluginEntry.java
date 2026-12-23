package org.rusherhack.client;

import java.io.File;
import org.rusherhack.client.impl.plugin.PluginMetadata;

public record PluginEntry(File file, PluginMetadata pluginMetadata) {
   public PluginMetadata getMetadata() {
      return this.pluginMetadata;
   }

   public File getFile() {
      return this.file;
   }
}
