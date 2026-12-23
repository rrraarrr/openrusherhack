package org.rusherhack.client.api;

import java.nio.file.Path;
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
import org.rusherhack.core.command.ICommandManager;
import org.rusherhack.core.event.IEventBus;
import org.rusherhack.core.feature.IFeatureManager;
import org.rusherhack.core.locale.Language;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.notification.NotificationType;

public final class RusherHackAPI {
   private static IRusherHack f_0002 = null;
   public static final boolean PLUGINS_ENABLED = System.getProperty("rusherhack.enablePlugins", "false").equals("true");

   public static IWaypointManager getWaypointManager() {
      return f_0002.getWaypointManager();
   }

   public static Colors colors() {
      return f_0002.colors();
   }

   public static IRenderer3D getRenderer3D() {
      return f_0002.getRenderer3D();
   }

   public static IThemeManager getThemeManager() {
      return f_0002.getThemeManager();
   }

   public static IBindManager getBindManager() {
      return f_0002.getBindManager();
   }

   public static IRusherHackRegistry getRegistry() {
      return f_0002.getRegistry();
   }

   public static Path getPath() {
      return f_0002.getPath();
   }

   @Deprecated
   public static void sendNotification(NotificationType notificationType, String str, String str2) {
      getNotificationManager().send(notificationType, str, str2);
   }

   public static IRelationManager getRelationManager() {
      return f_0002.getRelationManager();
   }

   public static IFieldRegistry getFieldRegistry() {
      return f_0002.getFieldRegistry();
   }

   public static IWindowManager getWindowManager() {
      return f_0002.getWindowManager();
   }

   public static Language getLanguage() {
      return f_0002.getLanguage();
   }

   public static IRotationManager getRotationManager() {
      return f_0002.getRotationManager();
   }

   public static IChunkProcessor getChunkProcessor() {
      return f_0002.getChunkProcessor();
   }

   public static IServerState getServerState() {
      return f_0002.getServerState();
   }

   @Deprecated
   public static void sendNotification(NotificationType notificationType, String str) {
      getNotificationManager().send(notificationType, "", str);
   }

   public static Fonts fonts() {
      return f_0002.fonts();
   }

   public static Entities entities() {
      return f_0002.entities();
   }

   public static IConfigManager getConfigManager() {
      return f_0002.getConfigManager();
   }

   public static IRenderer2D getRenderer2D() {
      return f_0002.getRenderer2D();
   }

   public static void schedule(Runnable task) {
      Globals.mc.schedule(task);
   }

   public static String getVersion() {
      return f_0002.getVersion();
   }

   public static Path getConfigPath() {
      return getPath().resolve("config");
   }

   public static IFeatureManager<IModule> getModuleManager() {
      return f_0002.getModuleManager();
   }

   public static IEventBus getEventBus() {
      return f_0002.getEventBus();
   }

   public static ICommandManager getCommandManager() {
      return f_0002.getCommandManager();
   }

   public static ILogger createLogger(String str) {
      return f_0002.createLogger(str);
   }

   public static INotificationManager getNotificationManager() {
      return f_0002.getNotificationManager();
   }

   public static IHudManager getHudManager() {
      return f_0002.getHudManager();
   }

   public static IInteractions interactions() {
      return f_0002.interactions();
   }
}
