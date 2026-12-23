package org.rusherhack.client.impl.plugin;

import com.google.gson.JsonObject;
import java.io.File;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import net.minecraft.SharedConstants;
import org.rusherhack.client.RusherHackImpl;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.config.JsonConfiguration;
import org.rusherhack.client.api.events.internal.EventRusherHack$Unload;
import org.rusherhack.client.api.plugin.IPlugin;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.logging.Logger;

public final class PluginManager {
   private final HashSet<PluginMetadata> pluginMetadataSet;
   private final HashSet<PluginMetadata> pluginMetadataSet2;
   private static final File file = new File(RusherHackClient.file2, "plugins");
   private final HashSet<PluginMetadata> pluginMetadataSet3;
   public static final boolean PLUGINS_ENABLED = System.getProperty("rusherhack.enablePlugins", "false").equals("true");
   private final HashMap<IPlugin, PluginMetadata> pluginMetadataMap = new HashMap<>();

   public static PluginMetadata parseMetadata(JsonObject json) {
      String str = json.getAsJsonPrimitive("Plugin-Class").getAsString();
      PluginMetadata pluginMetadata = new PluginMetadata(str);
      if (json.has("Name")) {
         pluginMetadata.setName(json.getAsJsonPrimitive("Name").getAsString());
      }

      if (json.has("Version")) {
         pluginMetadata.setVersion(json.getAsJsonPrimitive("Version").getAsString());
      }

      if (json.has("Description")) {
         pluginMetadata.setDescription(json.getAsJsonPrimitive("Description").getAsString());
      }

      if (json.has("URL")) {
         pluginMetadata.setUrl(json.getAsJsonPrimitive("URL").getAsString());
      }

      if (json.has("Authors")) {
         pluginMetadata.setAuthors((String[])JsonConfiguration.GSON.fromJson(json.getAsJsonArray("Authors"), String[].class));
      }

      if (json.has("Minecraft-Versions")) {
         pluginMetadata.setMinecraftVersions((String[])JsonConfiguration.GSON.fromJson(json.getAsJsonArray("Minecraft-Versions"), String[].class));
      }

      if (json.has("Mixin-Configs")) {
         pluginMetadata.setMixinConfigs((String[])JsonConfiguration.GSON.fromJson(json.getAsJsonArray("Mixin-Configs"), String[].class));
      }

      if (json.has("Access-Wideners")) {
         pluginMetadata.setAccessWideners((String[])JsonConfiguration.GSON.fromJson(json.getAsJsonArray("Access-Wideners"), String[].class));
      }

      return pluginMetadata;
   }

   public Collection<PluginMetadata> getPluginMetadataSet() {
      return this.pluginMetadataSet;
   }

   public Collection<PluginMetadata> getPluginMetadataSet3() {
      return this.pluginMetadataSet3;
   }

   public Collection<PluginMetadata> getPluginMetadataSet2() {
      return this.pluginMetadataSet2;
   }

   public HashMap<IPlugin, PluginMetadata> getLoadedPlugins() {
      return this.pluginMetadataMap;
   }

   private boolean isJarFile(File file2) {
      return file2.getName().endsWith(".jar");
   }

   @Subscribe
   public void onRusherHackUnload(EventRusherHack$Unload unload) {
      for (Iterator it = this.pluginMetadataMap.keySet().iterator(); it.hasNext(); ) {
         ((IPlugin)it.next()).onUnload();
      }

      this.pluginMetadataMap.clear();
      this.pluginMetadataSet.clear();
   }

   public static PluginMetadata loadMetadata(File file2) throws Exception {
      try (java.util.zip.ZipFile zipFile = new java.util.zip.ZipFile(file2)) {
         java.util.zip.ZipEntry zipEntry = zipFile.getEntry("rusherhack-plugin.json");
         if (zipEntry == null) {
            throw new Exception("Plugin metadata not found");
         }
         try (java.io.InputStream inputStream = zipFile.getInputStream(zipEntry)) {
            com.google.gson.stream.JsonReader jsonReader = new com.google.gson.stream.JsonReader(new java.io.InputStreamReader(inputStream));
            JsonObject json = JsonConfiguration.GSON.fromJson(jsonReader, JsonObject.class);
            return parseMetadata(json);
         }
      }
   }

   public void loadPlugins() {
      PluginMetadata pluginMetadata = null;
      Throwable t = null;
      byte b = 92;
      if (file.exists()) {
         if (PLUGINS_ENABLED) {
            HashMap<IPlugin, PluginMetadata> map = new HashMap<>();
            HashMap<org.rusherhack.client.PluginEntry, ClassLoader> map2;
            if ((map2 = RusherHackImpl.getCorePlugins()) != null) {
               map2.forEach((a2, b2) -> {
                  PluginMetadata pluginMetadata4 = a2.getMetadata();
                  this.pluginMetadataSet.add(pluginMetadata4);
                  this.pluginMetadataSet3.add(pluginMetadata4);

                  try {
                     String str5 = pluginMetadata4.getPluginClass();
                     IPlugin plugin = (IPlugin)b2.loadClass(JarEntryHelper.a(str5)).getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
                     map.put(plugin, pluginMetadata4);
                  } catch (Exception e) {
                     this.pluginMetadataSet2.add(pluginMetadata4);
                     Logger logger3 = RusherHackClient.logger;
                     Object[] args = new Object[]{pluginMetadata4.getName(), null};
                     args[1] = e;
                     logger3.error("Error starting core plugin: {0}", args);
                  }
               });
            }

            File[] files;
            int n = (files = file.listFiles()).length;
            int n2;
            int n3 = n2 = 0;

            while (true) {
               if (n3 >= n) {
                  map.forEach((a, b4) -> {
                     Logger logger4 = RusherHackClient.logger;
                     String name = b4.getName();
                     String str = b4.getAuthors() == null ? "" : " by " + String.join(", ", b4.getAuthors());
                     String str6 = b4.getVersion();
                     String str7 = name;
                     logger4.info("Loading plugin " + str7 + " " + str6 + str);

                     try {
                        a.onLoad();
                        this.pluginMetadataMap.put(a, b4);
                     } catch (Throwable e2) {
                        this.pluginMetadataSet2.add(b4);
                        logger4 = RusherHackClient.logger;
                        Object[] args2 = new Object[]{b4.getName(), null, null};
                        args2[1] = b4.getVersion();
                        args2[2] = e2;
                        logger4.error("Failed to load plugin {0} {1}", args2);
                     }
                  });
                  break;
               }

               File file2 = files[n2];
               if (b == 0) {
                  break;
               }

               label160:
               if (this.isJarFile(file2) || b == 0) {
                  PluginMetadata pluginMetadata2;
                  try {
                     pluginMetadata2 = loadMetadata(file2);
                  } catch (Exception e3) {
                     PluginMetadata pluginMetadata3 = new PluginMetadata("");
                     pluginMetadata3.setName(file2.getName());
                     this.pluginMetadataSet.add(pluginMetadata3);
                     this.pluginMetadataSet2.add(pluginMetadata3);
                     Logger logger = RusherHackClient.logger;
                     String str2 = "Failed to load plugin " + file2.getName();
                     logger.error(str2, new Object[]{e3});
                     break label160;
                  }

                  label153: {
                     label152: {
                        label151: {
                           String str3 = pluginMetadata2.getPluginClass();
                           if (b != 0) {
                              if (str3 == null) {
                                 break label151;
                              }

                              pluginMetadata = pluginMetadata2;
                              if (b == 0) {
                                 break label153;
                              }

                              str3 = pluginMetadata2.getName();
                           }

                           if (str3 != null) {
                              break label152;
                           }
                        }

                        RusherHackClient.logger.error("Failed to load plugin " + file2.getName() + ": Missing metadata");
                        if (b != 0) {
                           break label160;
                        }
                     }

                     pluginMetadata = pluginMetadata2;
                  }

                  label138: {
                     label173: {
                        String[] strings = pluginMetadata.getMixinConfigs();
                        if (b != 0) {
                           if (strings == null) {
                              break label173;
                           }

                           strings = pluginMetadata2.getMixinConfigs();
                        }

                        n3 = strings.length;
                        if (b == 0) {
                           break label138;
                        }

                        if (n3 > 0) {
                           n3 = 1;
                           break label138;
                        }
                     }

                     n3 = 0;
                  }

                  int n4;
                  label127: {
                     label174: {
                        n4 = n3;
                        String[] strings2 = pluginMetadata2.getAccessWideners();
                        if (b != 0) {
                           if (strings2 == null) {
                              break label174;
                           }

                           strings2 = pluginMetadata2.getAccessWideners();
                        }

                        n3 = strings2.length;
                        if (b == 0) {
                           break label127;
                        }

                        if (n3 > 0) {
                           n3 = 1;
                           break label127;
                        }
                     }

                     n3 = 0;
                  }

                  int n5 = n3;
                  n3 = n4;
                  if (b == 0) {
                     continue;
                  }

                  label116:
                  if (n4 == 0) {
                     if (b != 0) {
                        if (n5 != 0 && b != 0) {
                           break label116;
                        }

                        this.pluginMetadataSet.add(pluginMetadata2);
                        n4 = 0;
                     }

                     String[] strings3 = pluginMetadata2.getMinecraftVersions();
                     int n6 = strings3.length;
                     int n7;
                     n3 = n7 = 0;

                     while (true) {
                        if (n3 >= n6) {
                           n3 = n4;
                           break;
                        }

                        n3 = strings3[n7].equalsIgnoreCase(SharedConstants.getCurrentVersion().name()) ? 1 : 0;
                        if (b == 0) {
                           break;
                        }

                        if (b != 0) {
                           if (n3 != 0) {
                              byte b3;
                              n3 = b3 = 1;
                              break;
                           }

                           n3 = ++n7;
                        }
                     }

                     if (n3 == 0) {
                        this.pluginMetadataSet2.add(pluginMetadata2);
                        RusherHackClient.logger.warn("Plugin " + pluginMetadata2.getName() + " does not support this version of Minecraft.");
                        if (b != 0) {
                           break label116;
                        }
                     }

                     try {
                        PluginClassLoader pluginClassLoader = new PluginClassLoader(file2);

                        try {
                           IPlugin plugin2 = pluginClassLoader.instantiatePlugin(pluginMetadata2);
                           map.put(plugin2, pluginMetadata2);
                        } catch (Throwable e4) {
                           label87: {
                              try {
                                 pluginClassLoader.close();
                              } catch (Throwable e5) {
                                 t = e5;
                                 break label87;
                              }

                              t = e4;
                              if (b != 0) {
                                 throw e4;
                              }
                           }

                           Throwable t2 = t;
                           e4.addSuppressed(t2);
                           throw e4;
                        }

                        pluginClassLoader.close();
                     } catch (Exception e6) {
                        this.pluginMetadataSet2.add(pluginMetadata2);
                        Logger logger2 = RusherHackClient.logger;
                        String str4 = "Error loading plugin " + pluginMetadata2.getName();
                        logger2.error(str4, new Object[]{e6});
                     }
                  }
               }

               n3 = ++n2;
            }
         }
      }
   }

   public PluginManager() {
      this.pluginMetadataSet = new HashSet<>();
      this.pluginMetadataSet3 = new HashSet<>();
      this.pluginMetadataSet2 = new HashSet<>();
      if (PLUGINS_ENABLED) {
         RusherHackClient.eventBus.subscribe(this);
      }
   }
}
