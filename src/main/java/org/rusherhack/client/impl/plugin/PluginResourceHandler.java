package org.rusherhack.client.impl.plugin;

import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;

public final class PluginResourceHandler extends URLStreamHandler {
   public final PluginClassLoader pluginClassLoader;

   public PluginResourceHandler(PluginClassLoader pluginClassLoader2) {
      this.pluginClassLoader = pluginClassLoader2;
   }

   @Override
   public URLConnection openConnection(URL url) {
      return new PluginResourceConnection(this, url);
   }
}
