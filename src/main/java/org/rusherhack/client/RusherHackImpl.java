package org.rusherhack.client;

import com.google.gson.JsonObject;
import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.HashMap;
import org.rusherhack.client.api.IRusherHack;
import org.rusherhack.client.api.bind.IBindManager;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.system.Colors;
import org.rusherhack.client.api.system.Entities;
import org.rusherhack.client.api.system.Fonts;
import org.rusherhack.client.api.system.IChunkProcessor;
import org.rusherhack.client.api.system.IConfigManager;
import org.rusherhack.client.api.system.IFieldRegistry;
import org.rusherhack.client.api.system.IHudManager;
import org.rusherhack.client.api.system.IInteractions;
import org.rusherhack.client.api.system.INotificationManager;
import org.rusherhack.client.api.system.IRelationManager;
import org.rusherhack.client.api.system.IRotationManager;
import org.rusherhack.client.api.system.IRusherHackRegistry;
import org.rusherhack.client.api.system.IServerState;
import org.rusherhack.client.api.system.IWindowManager;
import org.rusherhack.client.api.system.waypoint.IWaypointManager;
import org.rusherhack.client.api.ui.theme.IThemeManager;
import org.rusherhack.client.impl.plugin.JarEntryHelper;
import org.rusherhack.client.impl.module.client.CustomFont;
import org.rusherhack.client.impl.module.client.ColorsModule;
import org.rusherhack.client.impl.manager.ServerState;
import org.rusherhack.client.impl.plugin.PluginManager;
import org.rusherhack.client.impl.plugin.PluginMetadata;
import org.rusherhack.client.impl.module.client.LanguageModule;
import org.rusherhack.client.impl.module.client.EntitiesModule;
import org.rusherhack.client.impl.render.Renderer3DImpl;
import org.rusherhack.client.impl.render.Renderer2DImpl;
import org.rusherhack.core.command.ICommandManager;
import org.rusherhack.core.event.IEventBus;
import org.rusherhack.core.feature.IFeatureManager;
import org.rusherhack.core.locale.Language;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.local.LocalAccess;

public final class RusherHackImpl implements IRusherHack {
   private RusherHackClient rusherHackClient;

   public static HashMap<PluginEntry, ClassLoader> getCorePlugins() {
      try {
         Class cls = Class.forName(JarEntryHelper.a("org.rusherhack.launcher.Bootstrap"));
         Class[] classArray = new Class[0];
         HashMap map = (HashMap)LocalAccess.invoke(cls.getDeclaredMethod(JarEntryHelper.b("getCorePlugins", cls, classArray), classArray), null, new Object[0]);
         HashMap map2 = new HashMap();
         map.forEach((a, b) -> {
            JsonObject json = (JsonObject)a;
            File file = new File(json.get("file").getAsString());
            PluginMetadata pluginMetadata = PluginManager.parseMetadata(json.getAsJsonObject("metadata"));
            PluginEntry pluginEntry = new PluginEntry(file, pluginMetadata);
            map2.put(pluginEntry, b);
         });
         return map2;
      } catch (Throwable e) {
         RusherHackClient.logger.error("Failed to run Bootstrap#getCorePlugins", new Object[]{e});
         return null;
      }
   }

   @Override
   public IThemeManager getThemeManager() {
      return this.rusherHackClient.getThemeManager();
   }

   @Override
   public Entities entities() {
      return EntitiesModule.INSTANCE;
   }

   @Override
   public Colors colors() {
      return ColorsModule.INSTANCE;
   }

   @Override
   public IServerState getServerState() {
      return ServerState.serverState;
   }

   @Override
   public IBindManager getBindManager() {
      return this.rusherHackClient.getBindManager();
   }

   public static void execMain(Runnable task) {

      try {
         Class cls = Class.forName(JarEntryHelper.a("org.rusherhack.launcher.Bootstrap"));
         Class[] classArray = new Class[]{Runnable.class};
         Method method = cls.getDeclaredMethod(JarEntryHelper.b("execMain", cls, classArray), classArray);
         LocalAccess.invoke(method, null, new Object[]{task});
      } catch (Throwable e) {
         RusherHackClient.logger.error("Failed to run Bootstrap#execMain", new Object[]{e});
      }
   }

   @Override
   public Language getLanguage() {
      return LanguageModule.INSTANCE != null ? LanguageModule.INSTANCE.language.getValue() : null;
   }

   @Override
   public IWindowManager getWindowManager() {
      return this.rusherHackClient.getWindowManager();
   }

   @Override
   public Fonts fonts() {
      return CustomFont.INSTANCE;
   }

   @Override
   public IWaypointManager getWaypointManager() {
      return this.rusherHackClient.getWaypointManager();
   }

   @Override
   public IRelationManager getRelationManager() {
      return this.rusherHackClient.getRelationManager();
   }

   @Override
   public IRenderer2D getRenderer2D() {
      return Renderer2DImpl.renderer2DImpl;
   }

   @Override
   public IRenderer3D getRenderer3D() {
      return Renderer3DImpl.renderer3DImpl;
   }

   @Override
   public ILogger createLogger(String str) {
      return new RusherHackLogger(str, RusherHackClient.logger, null);
   }

   @Override
   public IFeatureManager<IModule> getModuleManager() {
      return this.rusherHackClient.getModuleManager();
   }

   @Override
   public IRusherHackRegistry getRegistry() {
      return this.rusherHackClient.getRusherHackRegistry();
   }

   @Override
   public IFieldRegistry getFieldRegistry() {
      return this.rusherHackClient.getFieldRegistry();
   }

   @Override
   public String getVersion() {
      return BuildInfo.VERSION;
   }

   @Override
   public Path getPath() {
      return RusherHackClient.file2.toPath();
   }

   @Override
   public INotificationManager getNotificationManager() {
      return this.rusherHackClient.getNotificationManager();
   }

   @Override
   public IChunkProcessor getChunkProcessor() {
      return this.rusherHackClient.getChunkProcessorImpl();
   }

   @Override
   public ICommandManager getCommandManager() {
      return this.rusherHackClient.getClientCommandManager();
   }

   @Override
   public IConfigManager getConfigManager() {
      return this.rusherHackClient.getConfigManager();
   }

   @Override
   public IInteractions interactions() {
      return InteractionsImpl.interactionsImpl;
   }

   @Override
   public IEventBus getEventBus() {
      return RusherHackClient.eventBus;
   }

   public void setRusherHackClient(RusherHackClient rusherHackClient2) {
      this.rusherHackClient = rusherHackClient2;
   }

   @Override
   public IRotationManager getRotationManager() {
      return this.rusherHackClient.getRotationManager();
   }

   @Override
   public IHudManager getHudManager() {
      return this.rusherHackClient.getHudManager();
   }
}