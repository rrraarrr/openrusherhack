package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.config.GlobalConfig;

import java.util.Comparator;
import java.util.TreeMap;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.config.Configuration;
import org.rusherhack.client.api.events.internal.EventRusherHack$PostInit;
import org.rusherhack.client.api.system.IConfigManager;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.serialize.ISerializable;

public final class ConfigManager implements IConfigManager {
   private final TreeMap<Configuration, ISerializable<?>> configs = new TreeMap<>(
      Comparator.comparingInt(Configuration::getLoadPriority).thenComparing(Configuration::getName).thenComparingInt(Object::hashCode)
   );
   private boolean loaded;
   private final GlobalConfig globalConfig = new GlobalConfig();

   @Override
   public boolean saveConfig(Configuration configuration) {
      ISerializable serializable;
      if ((serializable = this.configs.get(configuration)) == null) {
         return false;
      }

      if (serializable.shouldSerialize(false)) {
         configuration.write(serializable);
      }

      return true;
   }

   @Subscribe(priority = 1)
   private void onRusherHackPostInit(EventRusherHack$PostInit postInit) {
      this.load();
   }

   public void unregisterConfig(Configuration configuration, boolean flag) {
      if (flag) {
         this.saveConfig(configuration);
      }

      this.configs.remove(configuration);
   }

   @Override
   public boolean reloadConfig(Configuration configuration) {
      ISerializable serializable;
      if ((serializable = this.configs.get(configuration)) == null) {
         return false;
      }

      if (serializable.shouldSerialize(false)) {
         configuration.read(serializable);
      }

      return true;
   }

   public ConfigManager() {
      this.loaded = false;
      RusherHackClient.eventBus.subscribe(this);
      this.registerConfig(this.globalConfig, this.globalConfig);
   }

   public void saveAll(boolean flag) {
      if (this.loaded) {
         RusherHackClient.logger.info("Saving configs...");
         this.configs.forEach((a, b) -> {
            ISerializable serializable = b;
            if (serializable.shouldSerialize(flag)) {
               a.write(serializable);
            }
         });
      }
   }

   @Override
   public void registerConfig(Configuration configuration, ISerializable<?> serializable) {
      this.configs.put(configuration, serializable);
   }

   public GlobalConfig getGlobalConfig() {
      return this.globalConfig;
   }

   @Override
   public void load() {
      RusherHackClient.logger.info("Loading configs...");
      this.configs.forEach(Configuration::read);
      this.loaded = true;
   }

   @Override
   public void save() {
      this.saveAll(false);
   }
}
