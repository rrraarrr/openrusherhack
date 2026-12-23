package org.rusherhack.client.api.system;

import org.rusherhack.client.api.config.Configuration;
import org.rusherhack.core.serialize.ISerializable;

public interface IConfigManager {
   void registerConfig(Configuration configuration, ISerializable<?> serializable);

   void save();

   boolean saveConfig(Configuration configuration);

   void load();

   boolean reloadConfig(Configuration configuration);
}
