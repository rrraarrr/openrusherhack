package org.rusherhack.client.impl.plugin;

import java.io.File;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.HashMap;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.plugin.IPlugin;

public final class PluginClassLoader extends URLClassLoader {
   private final HashMap<String, byte[]> hashMap = new HashMap<>();
   private final File file;
   private static final boolean DEBUG = System.getProperty("rusherhack.pluginDebug", "false").equals("true");
   final HashMap<String, byte[]> Z = new HashMap<>();

   public IPlugin instantiatePlugin(PluginMetadata pluginMetadata) {
      try {
         String str = pluginMetadata.getPluginClass();
         return (IPlugin)this.loadClass(JarEntryHelper.a(str)).getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   public PluginClassLoader(File file2) {
      super("RusherHack-Plugin/" + file2.getName(), new URL[0], RusherHackClient.class.getClassLoader());
      this.file = file2;
      this.loadJarEntries();
   }

   private void loadJarEntries() {
try (java.util.jar.JarFile jar = new java.util.jar.JarFile(this.file)) {
   java.util.Enumeration<java.util.jar.JarEntry> entries = jar.entries();
   while (entries.hasMoreElements()) {
      java.util.jar.JarEntry entry = entries.nextElement();
      if (entry.isDirectory()) continue;
      try (InputStream is = jar.getInputStream(entry)) {
         byte[] bytes = is.readAllBytes();
         String name = entry.getName();
         if (name.contains(".class")) {
            String cls = name.substring(0, name.length() - 6).replace('/', '.');
            this.hashMap.put(cls, bytes);
         } else {
            this.Z.put(name, bytes);
         }
      } catch (Throwable t) {
         RusherHackClient.logger.error("Error loading file {0} in plugin {1}", new Object[]{entry.getName(), this.file.getName(), t});
      }
   }
} catch (Exception e) {
   RusherHackClient.logger.error("Error loading assets for plugin {0}", new Object[]{this.file.getName(), e});
}
   }

   @Override
   public InputStream getResourceAsStream(String str) {
      if (DEBUG) {
         RusherHackClient.logger.info("PluginClassLoader getResourceAsStream: " + str);
      }

      return super.getResourceAsStream(str);
   }

   @Override
   public URL findResource(String str) {
      if (DEBUG) {
         RusherHackClient.logger.info("PluginClassLoader findResource: " + str);
      }

      if (this.Z.containsKey(str)) {
         try {
            return new URL("rusherhack_plugin_resource", null, -1, str, new PluginResourceHandler(this));
         } catch (MalformedURLException e) {
            e.printStackTrace();
         }
      }

      return super.findResource(str);
   }

   @Nullable
   @Override
   public URL getResource(String str) {
      if (DEBUG) {
         RusherHackClient.logger.info("PluginClassLoader getResource: " + str);
      }

      return super.getResource(str);
   }

   @Override
   public Class<?> loadClass(String str) throws ClassNotFoundException {
      if (DEBUG) {
         RusherHackClient.logger.info("PluginClassLoader loadClass: " + str);
      }

      return super.loadClass(JarEntryHelper.a(str), false);
   }

   @Override
   public void close() throws java.io.IOException {
      super.close();
   }

   @Override
   public Class<?> findClass(String str) throws ClassNotFoundException {
      if (DEBUG) {
         RusherHackClient.logger.info("PluginClassLoader findClass: " + str);
      }

      if (this.hashMap.containsKey(str)) {
         byte[] bytes = this.hashMap.get(str);
         int n = bytes.length;
         byte b = 0;
         return this.defineClass(str, bytes, b, n);
      } else {
         return super.findClass(str);
      }
   }
}
