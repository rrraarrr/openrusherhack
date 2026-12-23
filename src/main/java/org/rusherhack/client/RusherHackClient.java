package org.rusherhack.client;

import com.google.common.io.Files;
import com.mojang.blaze3d.platform.InputConstants;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Path;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.tutorial.TutorialSteps;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.bind.key.GLFWKey;
import org.rusherhack.client.api.bind.key.KeyboardKey;
import org.rusherhack.client.api.config.JsonConfiguration;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventQuit$Reason;
import org.rusherhack.client.api.events.internal.EventRusherHack$PostInit;
import org.rusherhack.client.api.events.internal.EventRusherHack$Unload;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.impl.plugin.JarEntryHelper;
import org.rusherhack.client.impl.manager.ResourceCacheManager;
import org.rusherhack.client.impl.manager.ConfigManager;
import org.rusherhack.client.impl.manager.BindManager;
import org.rusherhack.client.impl.manager.RotationManager;
import org.rusherhack.client.impl.module.client.ClickGUI;
import org.rusherhack.client.impl.manager.FieldRegistry;
import org.rusherhack.client.impl.manager.RelationManager;
import org.rusherhack.client.impl.auth.AltManager;
import org.rusherhack.client.impl.manager.WindowManager;
import org.rusherhack.client.impl.manager.RusherHackRegistry;
import org.rusherhack.client.impl.manager.ServerState;
import org.rusherhack.client.impl.plugin.PluginManager;
import org.rusherhack.client.impl.manager.ModuleManager;
import org.rusherhack.client.impl.manager.NotificationManager;
import org.rusherhack.client.impl.manager.MacroManager;
import org.rusherhack.client.impl.baritone.BaritonePathHelper;
import org.rusherhack.client.impl.baritone.BaritoneController;
import org.rusherhack.client.impl.manager.ThemeManager;
import org.rusherhack.client.impl.manager.ClientCommandManager;
import org.rusherhack.client.impl.manager.HudManager;
import org.rusherhack.client.impl.manager.WaypointManager;
import org.rusherhack.client.impl.render.ChamsShaderManager;
import org.rusherhack.client.impl.render.FontLoader;
import org.rusherhack.client.impl.render.BlurRenderer;
import org.rusherhack.core.event.EventBus;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.logging.Logger;
import org.rusherhack.local.LocalResources;
import oshi.SystemInfo;

public final class RusherHackClient {
   public static final long START_TIME = System.currentTimeMillis();
   private final ResourceCacheManager resourceCacheManager;
   private static final File file;
   private final NotificationManager notificationManager;
   private final PluginManager pluginManager;
   public static final boolean SODIUM_LOADED;
   private final RusherHackRegistry rusherHackRegistry;
   private final RelationManager relationManager;
   private final InternalData internalData = new InternalData();
   private final JsonConfiguration jsonConfiguration;
   public static final SystemInfo systemInfo;
   private final ThemeManager themeManager;
   private final BindManager bindManager;
   private final ClientCommandManager clientCommandManager;
   public static RusherHackClient rusherHackClient = null;
   private final ChunkProcessorImpl chunkProcessorImpl;
   private final ConfigManager configManager;
   private final WindowManager windowManager;
   public static final boolean IS_DEV_ENV;
   private final HudManager hudManager;
   public static final EventBus eventBus;
   public static final boolean BARITONE_LOADED;
   private final ModuleManager moduleManager;
   public static final File file2 = new File(System.getProperty("rusherhack.path", "rusherhack"));
   private final RotationManager rotationManager;
   private final MacroManager macroManager;
   private final AltManager altManager;
   private final WaypointManager waypointManager;
   private final FieldRegistry fieldRegistry;
   public static final Path path;
   public static final Logger logger;
   private static final RusherHackImpl rusherHackImpl;

   public static void initialize() {
      if (rusherHackClient != null) {
         rusherHackClient.shutdown();
         rusherHackClient = null;
      }

      rusherHackClient = new RusherHackClient();
      rusherHackClient.postInit();
   }

   public WaypointManager getWaypointManager() {
      return this.waypointManager;
   }

   public PluginManager getPluginManager() {
      return this.pluginManager;
   }

   public RusherHackRegistry getRusherHackRegistry() {
      return this.rusherHackRegistry;
   }

   public ModuleManager getModuleManager() {
      return this.moduleManager;
   }

   public InternalData getInternalData() {
      return this.internalData;
   }

   public BindManager getBindManager() {
      return this.bindManager;
   }

   public NotificationManager getNotificationManager() {
      return this.notificationManager;
   }

   public ClientCommandManager getClientCommandManager() {
      return this.clientCommandManager;
   }

   public MacroManager getMacroManager() {
      return this.macroManager;
   }

   public RotationManager getRotationManager() {
      return this.rotationManager;
   }

   private RusherHackClient() {
      this.jsonConfiguration = new JsonConfiguration(file);
      logger.info("Initializing rusherhack " + BuildInfo.VERSION);
      Object obj = null;
      if (!file2.exists()) {
         if (file2.mkdirs()) {
            logger.debug("Created path successfully: " + file2.getAbsolutePath());
         } else {
            logger.error("Failed to create path at: " + file2.getAbsolutePath());
         }
      } else {
         try {
            File[] files;
            if ((files = file2.listFiles()).length > 0 && !file.exists()) {
               File file3;
               File[] files2;
               label43: {
                  if (!(file3 = new File(file2, "legacy")).exists()) {
                     if (file3.mkdirs()) {
                        logger.debug("Created legacy folder successfully: " + file3.getAbsolutePath());
                        files2 = files;
                        break label43;
                     }

                     logger.error("Failed to create legacy folder at: " + file3.getAbsolutePath());
                  }

                  files2 = files;
               }

               File[] files3 = files2;
               int n = files3.length;

               for (int i = 0; i < n; ) {
                  File file4 = files3[i];
                  i++;
                  Files.move(file4, new File(file3, file4.getName()));
               }

               logger.info("Migrated legacy configs to legacy folder");
            }
         } catch (Exception e) {
            logger.error("Failed to migrate legacy rusherhack configs", new Object[]{e});
         }
      }

      LocalResources.install();
      FontLoader.loadFonts();
      MappingsHelper.initMappings();
      rusherHackImpl.setRusherHackClient(this);
      this.jsonConfiguration.read(this.internalData);
      this.rusherHackRegistry = new RusherHackRegistry();
      rusherHackClient = this;
      ModuleCategory.initializeCategories();
      this.configManager = new ConfigManager();
      rusherHackClient = this;
      this.fieldRegistry = new FieldRegistry();
      rusherHackClient = this;
      this.bindManager = new BindManager();
      rusherHackClient = this;
      this.chunkProcessorImpl = new ChunkProcessorImpl();
      rusherHackClient = this;
      this.notificationManager = new NotificationManager();
      rusherHackClient = this;
      this.rotationManager = new RotationManager();
      rusherHackClient = this;
      this.moduleManager = new ModuleManager(this.internalData.moduleProfile);
      rusherHackClient = this;
      this.themeManager = new ThemeManager();
      rusherHackClient = this;
      this.resourceCacheManager = new ResourceCacheManager();
      rusherHackClient = this;
      this.clientCommandManager = new ClientCommandManager();
      rusherHackClient = this;
      this.hudManager = new HudManager();
      rusherHackClient = this;
      this.relationManager = new RelationManager();
      rusherHackClient = this;
      this.waypointManager = new WaypointManager();
      rusherHackClient = this;
      this.macroManager = new MacroManager();
      rusherHackClient = this;
      this.altManager = new AltManager();
      rusherHackClient = this;
      this.windowManager = new WindowManager();
      rusherHackClient = this;
      this.pluginManager = new PluginManager();
      rusherHackClient = this;
      this.jsonConfiguration.setLoadPriority(100);
      this.configManager.registerConfig(this.jsonConfiguration, this.internalData);
      this.configManager.reloadConfig(this.jsonConfiguration);
      eventBus.subscribe(ServerState.serverState);
      eventBus.subscribe(NametagUtils.nametagUtils);
      eventBus.subscribe(PlayerUtils.class);
      eventBus.subscribe(ChamsShaderManager.class);
      BlurRenderer.INSTANCE = new BlurRenderer();
      if (obj == null) {
         if (BARITONE_LOADED) {
            eventBus.subscribe(BaritonePathHelper.baritoneController);
         }

         this.pluginManager.loadPlugins();
      }
   }

   public HudManager getHudManager() {
      return this.hudManager;
   }

   public WindowManager getWindowManager() {
      return this.windowManager;
   }

   public ChunkProcessorImpl getChunkProcessorImpl() {
      return this.chunkProcessorImpl;
   }

   public RelationManager getRelationManager() {
      return this.relationManager;
   }

   static {
      boolean flag = !(!"42b17c3c".isEmpty() && !System.getProperty("java.class.path").contains("idea_rt.jar"));

      IS_DEV_ENV = flag;
      eventBus = new EventBus();
      path = new File(file2, "logs").toPath();
      logger = new RusherHackLogger("RusherHack", null, path);
      rusherHackImpl = new RusherHackImpl();
      systemInfo = new SystemInfo();

      try {
         Field field = RusherHackAPI.class.getDeclaredField("f_0002");
         field.setAccessible(true);
         field.set(null, rusherHackImpl);
         field.setAccessible(false);
      } catch (IllegalAccessException | NoSuchFieldException e) {
         logger.warn("Failed to initialize API: ", new Object[]{e});
      }

      boolean flag2;
      try {
         if (Class.forName(JarEntryHelper.a("baritone.api.utils.BetterBlockPos")) != null) {
            flag2 = true;
            BaritonePathHelper.baritoneController = new BaritoneController();
         } else {
            flag2 = false;
         }
      } catch (ClassNotFoundException e2) {
         flag2 = false;
      }

      BARITONE_LOADED = flag2;

      boolean flag3;
      try {
         if (Class.forName(JarEntryHelper.a("net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter")) != null) {
            flag3 = true;
         } else {
            flag3 = false;
         }
      } catch (ClassNotFoundException e3) {
         flag3 = false;
      }

      SODIUM_LOADED = flag3;
      file = new File("rusherhack", "internal.json");
   }

   public void shutdown() {
      eventBus.post(new EventQuit(EventQuit$Reason.GAME_QUIT), Stage.POST);
      eventBus.post(new EventRusherHack$Unload(), Stage.ON);
      this.configManager.save();
      eventBus.post(new EventRusherHack$Unload(), Stage.POST);
      eventBus.clear();
      logger.info("RusherHack Stopped");
   }

   public FieldRegistry getFieldRegistry() {
      return this.fieldRegistry;
   }

   public AltManager getAltManager() {
      return this.altManager;
   }

   public ThemeManager getThemeManager() {
      return this.themeManager;
   }

   public ConfigManager getConfigManager() {
      return this.configManager;
   }

   public void postInit() {
      logger.info("rusherhack " + BuildInfo.VERSION + " finished loading.");
      eventBus.post(new EventRusherHack$PostInit());
      KeyMapping keyMapping = Globals.mc.options.keySocialInteractions;
      ToggleableModule module = this.getModuleManager().getModule(ClickGUI.class);
      Object obj;
      GLFWKey glfwKey;
      if ((obj = this.getBindManager().getBindRegistry().get(module)) instanceof GLFWKey
         && (glfwKey = (GLFWKey)obj) instanceof KeyboardKey
         && glfwKey.getKeyCode() == 80
         && keyMapping.matches(glfwKey.toKeyEvent())) {
         keyMapping.setKey(InputConstants.UNKNOWN);
      }

      Globals.mc.options.tutorialStep = TutorialSteps.NONE;
   }
}
