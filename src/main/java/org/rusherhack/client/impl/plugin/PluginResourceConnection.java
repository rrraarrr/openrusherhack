package org.rusherhack.client.impl.plugin;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;

public final class PluginResourceConnection extends URLConnection {
   public final PluginResourceHandler pluginResourceHandler;

   public PluginResourceConnection(PluginResourceHandler pluginResourceHandler2, URL url) {
      super(url);
      this.pluginResourceHandler = pluginResourceHandler2;
   }

   @Override
   public InputStream getInputStream() {
      String str = this.url.getFile();
      return new ByteArrayInputStream(this.pluginResourceHandler.pluginClassLoader.Z.get(str));
   }

   @Override
   public void connect() {
   }

   @Override
   public long getContentLengthLong() {
      String str = this.url.getFile();
      return this.pluginResourceHandler.pluginClassLoader.Z.get(str).length;
   }
}
