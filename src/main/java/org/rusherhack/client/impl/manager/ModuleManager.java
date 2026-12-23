package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.baritone.BaritoneModule;
import org.rusherhack.client.impl.gui.window.ConfigsWindow;
import org.rusherhack.client.impl.module.client.ColorsModule;
import org.rusherhack.client.impl.module.client.ConfigModule;
import org.rusherhack.client.impl.module.client.EntitiesModule;
import org.rusherhack.client.impl.module.client.LanguageModule;
import org.rusherhack.client.impl.module.client.MainMenuModule;
import org.rusherhack.client.impl.module.client.RotationsModule;
import org.rusherhack.client.impl.module.client.ThemeModule;
import org.rusherhack.client.impl.module.chat.Announcer;
import org.rusherhack.client.impl.module.chat.AntiSpam;
import org.rusherhack.client.impl.module.chat.ArmorAlert;
import org.rusherhack.client.impl.module.chat.AutoReply;
import org.rusherhack.client.impl.module.chat.ChatAppend;
import org.rusherhack.client.impl.module.chat.ChatColors;
import org.rusherhack.client.impl.module.chat.ExtraChat;
import org.rusherhack.client.impl.module.chat.FancyChat;
import org.rusherhack.client.impl.module.chat.GreenText;
import org.rusherhack.client.impl.module.chat.Greeter;
import org.rusherhack.client.impl.module.chat.LagDetector;
import org.rusherhack.client.impl.module.chat.RusherCrypt;
import org.rusherhack.client.impl.module.chat.Spammer;
import org.rusherhack.client.impl.module.chat.Timestamps;
import org.rusherhack.client.impl.module.chat.Translate;
import org.rusherhack.client.impl.module.client.Background;
import org.rusherhack.client.impl.module.client.DebugModule;
import org.rusherhack.client.impl.module.client.Capes;
import org.rusherhack.client.impl.module.client.ClickGUI;
import org.rusherhack.client.impl.module.client.CustomFont;
import org.rusherhack.client.impl.module.client.HUD;
import org.rusherhack.client.impl.module.client.RichPresence;
import org.rusherhack.client.impl.module.client.Windows;
import org.rusherhack.client.impl.module.combat.Anchor;
import org.rusherhack.client.impl.module.combat.Aura;
import org.rusherhack.client.impl.module.combat.AutoArmor;
import org.rusherhack.client.impl.module.combat.AutoCrystal;
import org.rusherhack.client.impl.module.combat.AutoDisconnect;
import org.rusherhack.client.impl.module.combat.AutoEXP;
import org.rusherhack.client.impl.module.combat.AutoHole;
import org.rusherhack.client.impl.module.combat.AutoSurround;
import org.rusherhack.client.impl.module.combat.AutoTotem;
import org.rusherhack.client.impl.module.combat.AutoTrap;
import org.rusherhack.client.impl.module.combat.AutoWeb;
import org.rusherhack.client.impl.module.combat.BowAimbot;
import org.rusherhack.client.impl.module.combat.BowSpam;
import org.rusherhack.client.impl.module.combat.Criticals;
import org.rusherhack.client.impl.module.combat.HoleFiller;
import org.rusherhack.client.impl.module.combat.HotbarReplenish;
import org.rusherhack.client.impl.module.combat.Ignite;
import org.rusherhack.client.impl.module.combat.PvpInfo;
import org.rusherhack.client.impl.module.combat.Quiver;
import org.rusherhack.client.impl.module.combat.TriggerBot;
import org.rusherhack.client.impl.module.misc.AntiAFK;
import org.rusherhack.client.impl.module.misc.AntiAim;
import org.rusherhack.client.impl.module.misc.AntiHunger;
import org.rusherhack.client.impl.module.misc.AntiPacket;
import org.rusherhack.client.impl.module.misc.AntiQuit;
import org.rusherhack.client.impl.module.misc.AutoAccept;
import org.rusherhack.client.impl.module.misc.AutoMount;
import org.rusherhack.client.impl.module.misc.AutoNametag;
import org.rusherhack.client.impl.module.misc.AutoReconnect;
import org.rusherhack.client.impl.module.misc.AutoRespawn;
import org.rusherhack.client.impl.module.misc.AutoShear;
import org.rusherhack.client.impl.module.misc.AutoSorter;
import org.rusherhack.client.impl.module.misc.AutoTrader;
import org.rusherhack.client.impl.module.misc.ExtraChest;
import org.rusherhack.client.impl.module.misc.ExtraCraft;
import org.rusherhack.client.impl.module.misc.ExtraScreenshot;
import org.rusherhack.client.impl.module.misc.ExtraSign;
import org.rusherhack.client.impl.module.misc.ExtraTab;
import org.rusherhack.client.impl.module.misc.ExtraTooltips;
import org.rusherhack.client.impl.module.misc.Gamemode;
import org.rusherhack.client.impl.module.misc.HitboxIgnore;
import org.rusherhack.client.impl.module.misc.LagReducer;
import org.rusherhack.client.impl.module.misc.NoForceRotate;
import org.rusherhack.client.impl.module.misc.Notifier;
import org.rusherhack.client.impl.module.misc.PingSpoof;
import org.rusherhack.client.impl.module.misc.PortalGui;
import org.rusherhack.client.impl.module.misc.SkinBlink;
import org.rusherhack.client.impl.module.movement.AutoWalk;
import org.rusherhack.client.impl.module.movement.BoatFly;
import org.rusherhack.client.impl.module.movement.ElytraFly;
import org.rusherhack.client.impl.module.movement.ElytraTweaks;
import org.rusherhack.client.impl.module.movement.EntityControl;
import org.rusherhack.client.impl.module.movement.EntitySpeed;
import org.rusherhack.client.impl.module.movement.Flight;
import org.rusherhack.client.impl.module.movement.IceSpeed;
import org.rusherhack.client.impl.module.movement.InventoryMove;
import org.rusherhack.client.impl.module.movement.Jesus;
import org.rusherhack.client.impl.module.movement.NoFall;
import org.rusherhack.client.impl.module.movement.NoJumpDelay;
import org.rusherhack.client.impl.module.movement.NoSlow;
import org.rusherhack.client.impl.module.movement.Parkour;
import org.rusherhack.client.impl.module.movement.Safewalk;
import org.rusherhack.client.impl.module.movement.Speed;
import org.rusherhack.client.impl.module.movement.Sprint;
import org.rusherhack.client.impl.module.movement.Step;
import org.rusherhack.client.impl.module.movement.TridentTweaks;
import org.rusherhack.client.impl.module.movement.Velocity;
import org.rusherhack.client.impl.module.movement.WaterSpeed;
import org.rusherhack.client.impl.module.player.AntiLevitation;
import org.rusherhack.client.impl.module.player.AutoBreed;
import org.rusherhack.client.impl.module.player.AutoEat;
import org.rusherhack.client.impl.module.player.AutoFish;
import org.rusherhack.client.impl.module.player.AutoMine;
import org.rusherhack.client.impl.module.player.AutoTool;
import org.rusherhack.client.impl.module.player.AutoWither;
import org.rusherhack.client.impl.module.player.Blink;
import org.rusherhack.client.impl.module.player.ChorusControl;
import org.rusherhack.client.impl.module.player.FastUse;
import org.rusherhack.client.impl.module.player.GhostHand;
import org.rusherhack.client.impl.module.player.InventoryCleaner;
import org.rusherhack.client.impl.module.player.MiddleClick;
import org.rusherhack.client.impl.module.player.MultiTask;
import org.rusherhack.client.impl.module.player.PacketLogger;
import org.rusherhack.client.impl.module.player.Phase;
import org.rusherhack.client.impl.module.player.PortalGodMode;
import org.rusherhack.client.impl.module.player.Reach;
import org.rusherhack.client.impl.module.player.RotationLock;
import org.rusherhack.client.impl.module.player.Swing;
import org.rusherhack.client.impl.module.player.TickShift;
import org.rusherhack.client.impl.module.player.XCarry;
import org.rusherhack.client.impl.module.render.BlockOutline;
import org.rusherhack.client.impl.module.render.Borders;
import org.rusherhack.client.impl.module.render.BossStack;
import org.rusherhack.client.impl.module.render.BreadCrumbs;
import org.rusherhack.client.impl.module.render.BreakESP;
import org.rusherhack.client.impl.module.render.Chams;
import org.rusherhack.client.impl.module.render.Crosshair;
import org.rusherhack.client.impl.module.render.ESP;
import org.rusherhack.client.impl.module.render.FreeLook;
import org.rusherhack.client.impl.module.render.Freecam;
import org.rusherhack.client.impl.module.render.FullBright;
import org.rusherhack.client.impl.module.render.Hitmarkers;
import org.rusherhack.client.impl.module.render.HoleESP;
import org.rusherhack.client.impl.module.render.LogoutSpots;
import org.rusherhack.client.impl.module.render.Nametags;
import org.rusherhack.client.impl.module.render.NoRender;
import org.rusherhack.client.impl.module.render.RainbowEnchant;
import org.rusherhack.client.impl.module.render.RangeCircle;
import org.rusherhack.client.impl.module.render.Search;
import org.rusherhack.client.impl.module.render.Tracers;
import org.rusherhack.client.impl.module.render.Trajectories;
import org.rusherhack.client.impl.module.render.ViewClip;
import org.rusherhack.client.impl.module.render.ViewModel;
import org.rusherhack.client.impl.module.render.Xray;
import org.rusherhack.client.impl.module.render.Zoom;
import org.rusherhack.client.impl.module.world.AirPlace;
import org.rusherhack.client.impl.module.world.AutoTunnel;
import org.rusherhack.client.impl.module.world.Avoid;
import org.rusherhack.client.impl.module.world.BaseFinder;
import org.rusherhack.client.impl.module.world.BlockTweaks;
import org.rusherhack.client.impl.module.world.ClientSideTime;
import org.rusherhack.client.impl.module.world.Environment;
import org.rusherhack.client.impl.module.world.FastBreak;
import org.rusherhack.client.impl.module.world.FastPlace;
import org.rusherhack.client.impl.module.world.ForcePlace;
import org.rusherhack.client.impl.module.world.LiquidInteract;
import org.rusherhack.client.impl.module.world.MobOwner;
import org.rusherhack.client.impl.module.world.NewChunks;
import org.rusherhack.client.impl.module.world.NoGlitchBlocks;
import org.rusherhack.client.impl.module.world.NoMineAnimation;
import org.rusherhack.client.impl.module.world.Nuker;
import org.rusherhack.client.impl.module.world.Scaffold;
import org.rusherhack.client.impl.module.world.SelfBlock;
import org.rusherhack.client.impl.module.world.SourceRemover;
import org.rusherhack.client.impl.module.world.TimerModule;
import org.rusherhack.client.impl.module.world.Waypoints;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.config.JsonConfiguration;
import org.rusherhack.client.api.events.internal.EventRusherHack$PostInit;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.client.api.feature.module.Module;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.feature.IFeature;
import org.rusherhack.core.feature.IFeatureManager;
import org.rusherhack.core.interfaces.INamed;
import org.rusherhack.core.serialize.JsonSerializable;

public final class ModuleManager implements IFeatureManager<IModule>, JsonSerializable {
   private final HashSet<IModule> iModuleSet;
   private boolean coreModulesRegistered;
   private JsonConfiguration jsonConfiguration;
   private final List<IModule> iModuleList;

   public String getConfigName() {
      return this.jsonConfiguration.getFile().getName().replace(".json", "");
   }

   public <T extends IFeature> T getModule(Class<T> cls) {
      Iterator it = this.iModuleList.iterator();

      while (it.hasNext()) {
         IModule module;
         if ((module = (IModule)it.next()).getClass() == cls) {
            return (T)module;
         }
      }

      return null;
   }

   @Override
   public Optional<IModule> getFeature(String str) {
      Iterator it = this.iModuleList.iterator();

      while (it.hasNext()) {
         String[] strings;
         IModule module;
         int n = (strings = (module = (IModule)it.next()).getAliases()).length;

         for (int i = 0; i < n; i++) {
            if (strings[i].equalsIgnoreCase(str)) {
               return Optional.of(module);
            }
         }
      }

      return Optional.empty();
   }

   public ModuleManager(String str) {
      super();

      this.iModuleList = new ArrayList<>();
      this.coreModulesRegistered = false;
      this.iModuleSet = new HashSet<>();
      this.registerBuiltinModules();
      this.coreModulesRegistered = true;
      this.jsonConfiguration = JsonConfiguration.createConfiguration("modules", str);
      RusherHackClient.rusherHackClient.getConfigManager().registerConfig(this.jsonConfiguration, this);
      RusherHackClient.eventBus.subscribe(this);
   }

   public void registerModule(IModule module) {
      this.iModuleList.add(module);
      RusherHackClient.eventBus.subscribe(module);
      if (this.coreModulesRegistered) {
         this.iModuleSet.add(module);
      }

      RusherHackClient.rusherHackClient.getRusherHackRegistry().register(module);
   }

   @Subscribe
   private void onRusherHackPostInit(EventRusherHack$PostInit postInit) {
      Iterator it = this.getIModuleList().iterator();

      while (it.hasNext()) {
         IModule module;
         AbstractCommand cmd;
         if ((module = (IModule)it.next()) instanceof Module && (cmd = ((Module)module).createCommand()) != null) {
            RusherHackClient.rusherHackClient.getClientCommandManager().registerFeature(cmd);
         }
      }
   }

   public List<File> getConfigFiles() {
      ArrayList list = new ArrayList();
      File[] files;
      int n = (files = ConfigModule.file.listFiles()).length;

      for (int i = 0; i < n; i++) {
         File file;
         if (!(file = files[i]).isDirectory() && file.getName().endsWith(".json")) {
            list.add(file);
         }
      }

      return list;
   }

   public void switchConfig(String str, boolean flag) {
      JsonConfiguration jsonConfiguration2;
      if (!(jsonConfiguration2 = JsonConfiguration.createConfiguration("modules", str)).getFile().exists()) {
         jsonConfiguration2.write(this);
      }

      if (flag) {
         RusherHackClient.rusherHackClient.getConfigManager().saveConfig(RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig());
      }

      RusherHackClient.rusherHackClient.getConfigManager().unregisterConfig(this.jsonConfiguration, flag);
      this.jsonConfiguration = jsonConfiguration2;
      RusherHackClient.rusherHackClient.getConfigManager().registerConfig(this.jsonConfiguration, this);
      RusherHackClient.rusherHackClient.getConfigManager().reloadConfig(this.jsonConfiguration);
      RusherHackClient.rusherHackClient.getConfigManager().reloadConfig(RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig());
      RusherHackClient.rusherHackClient.getInternalData().setModuleProfile(str);
      RusherHackAPI.schedule(() -> ConfigsWindow.INSTANCE.refreshConfigs());
   }

   public boolean isExternalModule(IModule module) {
      return this.iModuleSet.contains(module);
   }

   public JsonElement toJson() {
      JsonArray array = new JsonArray();

      for (Iterator it = this.iModuleList.iterator(); it.hasNext(); ) {
         IModule module = (IModule)it.next();
         array.add((JsonElement)module.serialize());
      }

      return array;
   }

   public List<IModule> getIModuleList() {
      return this.iModuleList;
   }

   private void registerBuiltinModules() {
      if (RusherHackClient.IS_DEV_ENV) {
         this.registerModule(new DebugModule());
      }

      if (RusherHackClient.BARITONE_LOADED) {
         this.registerModule(new BaritoneModule());
      }

      this.registerModule(new ConfigModule());
      this.registerModule(new Background());
      this.registerModule(new Capes());
      this.registerModule(new ClickGUI());
      this.registerModule(new ColorsModule());
      this.registerModule(new EntitiesModule());
      this.registerModule(new CustomFont());
      this.registerModule(new HUD());
      this.registerModule(new LanguageModule());
      this.registerModule(new MainMenuModule());
      this.registerModule(new RotationsModule());
      this.registerModule(new ThemeModule());
      this.registerModule(new Windows());
      this.registerModule(new Announcer());
      this.registerModule(new AntiSpam());
      this.registerModule(new ArmorAlert());
      this.registerModule(new AutoReply());
      this.registerModule(new ChatAppend());
      this.registerModule(new ChatColors());
      this.registerModule(new ExtraChat());
      this.registerModule(new FancyChat());
      this.registerModule(new GreenText());
      this.registerModule(new Greeter());
      this.registerModule(new LagDetector());
      this.registerModule(new RusherCrypt());
      this.registerModule(new Spammer());
      this.registerModule(new Timestamps());
      this.registerModule(new Translate());
      this.registerModule(new Anchor());
      this.registerModule(new Aura());
      this.registerModule(new AutoArmor());
      this.registerModule(new AutoCrystal());
      this.registerModule(new AutoDisconnect());
      this.registerModule(new AutoEXP());
      this.registerModule(new AutoSurround());
      this.registerModule(new AutoTotem());
      this.registerModule(new AutoTrap());
      this.registerModule(new AutoWeb());
      this.registerModule(new BowAimbot());
      this.registerModule(new BowSpam());
      this.registerModule(new Criticals());
      this.registerModule(new HoleFiller());
      this.registerModule(new HotbarReplenish());
      this.registerModule(new Ignite());
      this.registerModule(new PvpInfo());
      this.registerModule(new Quiver());
      this.registerModule(new TriggerBot());
      if (RusherHackClient.BARITONE_LOADED) {
         this.registerModule(new AutoHole());
      }

      this.registerModule(new AntiAFK());
      this.registerModule(new AntiAim());
      this.registerModule(new AntiHunger());
      this.registerModule(new AntiPacket());
      this.registerModule(new AntiQuit());
      this.registerModule(new AutoAccept());
      this.registerModule(new AutoMount());
      this.registerModule(new AutoNametag());
      this.registerModule(new AutoReconnect());
      this.registerModule(new AutoRespawn());
      this.registerModule(new AutoShear());
      this.registerModule(new AutoTrader());
      if (RusherHackClient.BARITONE_LOADED) {
         this.registerModule(new AutoSorter());
      }

      this.registerModule(new ExtraChest());
      this.registerModule(new ExtraCraft());
      this.registerModule(new ExtraScreenshot());
      this.registerModule(new ExtraSign());
      this.registerModule(new ExtraTab());
      this.registerModule(new ExtraTooltips());
      this.registerModule(new Gamemode());
      this.registerModule(new HitboxIgnore());
      this.registerModule(new LagReducer());
      this.registerModule(new NoForceRotate());
      this.registerModule(new Notifier());
      this.registerModule(new PingSpoof());
      this.registerModule(new PortalGui());
      this.registerModule(new RichPresence());
      this.registerModule(new SkinBlink());
      this.registerModule(new AutoWalk());
      this.registerModule(new BoatFly());
      this.registerModule(new ElytraFly());
      this.registerModule(new ElytraTweaks());
      this.registerModule(new EntityControl());
      this.registerModule(new EntitySpeed());
      this.registerModule(new Flight());
      this.registerModule(new IceSpeed());
      this.registerModule(new InventoryMove());
      this.registerModule(new Jesus());
      this.registerModule(new NoFall());
      this.registerModule(new NoJumpDelay());
      this.registerModule(new NoSlow());
      this.registerModule(new Parkour());
      this.registerModule(new Safewalk());
      this.registerModule(new Speed());
      this.registerModule(new Sprint());
      this.registerModule(new Step());
      this.registerModule(new TridentTweaks());
      this.registerModule(new Velocity());
      this.registerModule(new WaterSpeed());
      this.registerModule(new AntiLevitation());
      this.registerModule(new AutoBreed());
      this.registerModule(new AutoEat());
      this.registerModule(new AutoFish());
      this.registerModule(new AutoMine());
      this.registerModule(new AutoTool());
      this.registerModule(new AutoWither());
      this.registerModule(new Blink());
      this.registerModule(new ChorusControl());
      this.registerModule(new FastUse());
      this.registerModule(new GhostHand());
      this.registerModule(new InventoryCleaner());
      this.registerModule(new MiddleClick());
      this.registerModule(new MultiTask());
      this.registerModule(new PacketLogger());
      this.registerModule(new Phase());
      this.registerModule(new PortalGodMode());
      this.registerModule(new Reach());
      this.registerModule(new RotationLock());
      this.registerModule(new Swing());
      this.registerModule(new TickShift());
      this.registerModule(new XCarry());
      this.registerModule(new BlockOutline());
      this.registerModule(new Borders());
      this.registerModule(new BossStack());
      this.registerModule(new BreadCrumbs());
      this.registerModule(new BreakESP());
      this.registerModule(new Chams());
      this.registerModule(new Crosshair());
      this.registerModule(new ESP());
      this.registerModule(new Freecam());
      this.registerModule(new FreeLook());
      this.registerModule(new FullBright());
      this.registerModule(new Hitmarkers());
      this.registerModule(new HoleESP());
      this.registerModule(new LogoutSpots());
      this.registerModule(new Nametags());
      this.registerModule(new NoRender());
      this.registerModule(new RainbowEnchant());
      this.registerModule(new RangeCircle());
      this.registerModule(new Search());
      this.registerModule(new Tracers());
      this.registerModule(new Trajectories());
      this.registerModule(new ViewClip());
      this.registerModule(new ViewModel());
      this.registerModule(new Xray());
      this.registerModule(new Zoom());
      this.registerModule(new AirPlace());
      this.registerModule(new AutoTunnel());
      this.registerModule(new Avoid());
      this.registerModule(new BaseFinder());
      this.registerModule(new BlockTweaks());
      this.registerModule(new ClientSideTime());
      this.registerModule(new Environment());
      this.registerModule(new FastBreak());
      this.registerModule(new FastPlace());
      this.registerModule(new ForcePlace());
      this.registerModule(new LiquidInteract());
      this.registerModule(new MobOwner());
      this.registerModule(new NewChunks());
      this.registerModule(new NoGlitchBlocks());
      this.registerModule(new NoMineAnimation());
      this.registerModule(new Nuker());
      this.registerModule(new Scaffold());
      this.registerModule(new SelfBlock());
      this.registerModule(new SourceRemover());
      this.registerModule(new TimerModule());
      this.registerModule(new Waypoints());
      this.iModuleList.sort(Comparator.comparing(INamed::getName));
   }

   public boolean fromJson(JsonElement element) {
      Iterator it = element.getAsJsonArray().iterator();
      boolean flag = false;

      while (it.hasNext()) {
         JsonElement element2 = (JsonElement)it.next();

         try {
            JsonObject json;
            String str = (json = element2.getAsJsonObject()).get("name").getAsString();
            this.getFeature(str).ifPresent(a -> {
               IModule module = a;
               JsonObject json2 = json;
               module.deserialize(json2);
            });
         } catch (Throwable e) {
            RusherHackClient.logger.error("Failed to deserialize module", new Object[]{e});
            if (flag) {
               break;
            }
         }
      }

      return true;
   }
   public void registerFeature(org.rusherhack.client.api.feature.module.IModule _a0) { this.registerModule(_a0); }
   public java.util.List getFeatures() { return this.getIModuleList(); }
   public boolean deserialize(com.google.gson.JsonElement _a0) { return this.fromJson(_a0); }
   public com.google.gson.JsonElement serialize() { return this.toJson(); }
}
