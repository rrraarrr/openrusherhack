package org.rusherhack.client.impl.module.client;
import org.rusherhack.client.impl.config.ConfigSubCommand;
import org.rusherhack.client.impl.manager.ConfigFeatureCommand;
import org.rusherhack.client.impl.manager.ConfigManager;

import java.io.File;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.internal.EventRusherHack$Unload;
import org.rusherhack.client.api.feature.module.Module;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class ConfigModule extends Module {
   private final NumberSetting<Integer> interval;
   public static final File file = RusherHackAPI.getConfigPath().resolve("modules").toFile();
   private final AtomicBoolean atomicBoolean;
   private final Timer timer;
   private final BooleanSetting autoSave;

   @Subscribe
   private void onRusherHackUnload(EventRusherHack$Unload unload) {
   }

   @Subscribe(stage = Stage.PRE)
   private void onUpdate(EventUpdate event) {
      if ((Boolean)this.autoSave.getValue() && this.timer.passed(TimeUnit.MINUTES.toMillis(this.interval.getValue().intValue())) && !this.atomicBoolean.get()) {
         this.atomicBoolean.set(true);
         ConfigManager configManager = RusherHackClient.rusherHackClient.getConfigManager();
         configManager.saveAll(true);
         this.timer.reset();
         this.atomicBoolean.set(false);
      }
   }

   @Override
   public AbstractCommand createCommand() {
      ConfigFeatureCommand configFeatureCommand = new ConfigFeatureCommand(this, this);
      ConfigSubCommand configSubCommand = new ConfigSubCommand(this, "globals", "Modify global config");
      configFeatureCommand.registerSubCommand(configSubCommand);
      return configFeatureCommand;
   }

   public ConfigModule() {
      super("Config", "Settings for rusherhack's config system", ModuleCategory.CLIENT);
      this.autoSave = new BooleanSetting("AutoSave", true);
      Integer n = 5;
      this.interval = new NumberSetting<>("Interval", "Minutes between autosaving", n, 1, 15).clampMin();
      this.timer = new Timer();
      this.atomicBoolean = new AtomicBoolean(false);
      this.autoSave.addSubSettings(new Setting[]{this.interval});
      this.registerSettings(new Setting[]{this.autoSave});
      RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this);
   }
}
