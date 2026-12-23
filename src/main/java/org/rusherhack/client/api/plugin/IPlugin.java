package org.rusherhack.client.api.plugin;

import org.rusherhack.core.logging.ILogger;

public interface IPlugin {
   ILogger getLogger();

   void onLoad();

   void onUnload();
}
