package org.rusherhack.client.impl.gui.list;
import org.rusherhack.client.impl.gui.window.ConfigsWindow;
import org.rusherhack.client.impl.manager.ModuleManager;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.content.ListItemContent;
import org.rusherhack.client.api.ui.window.context.ContextAction;
import org.rusherhack.client.api.ui.window.view.ListView$Column;

public final class ConfigItemContent extends ListItemContent {
   public final ConfigsWindow configsWindow;
   public final File file;

   public boolean isActive() {
      return this.getConfigName().equalsIgnoreCase(RusherHackClient.rusherHackClient.getModuleManager().getConfigName());
   }

   public ConfigItemContent(ConfigsWindow configsWindow2, Window window, File file2) {
      super(window, configsWindow2.listView);
      this.configsWindow = configsWindow2;
      this.file = file2;
   }

   public String getConfigName() {
      return this.file.getName().replace(".json", "");
   }

   @Override
   public void onDoubleClick() {
      String str = this.getConfigName();
      ModuleManager moduleManager = RusherHackClient.rusherHackClient.getModuleManager();
      moduleManager.switchConfig(str, true);
   }

   @Override
   public String getAsString(ListView$Column column) {
      return column == this.configsWindow.nameColumn ? this.getConfigName() : "null";
   }

   @Nullable
   @Override
   public List<ContextAction> getContextMenu() {
      ArrayList list = new ArrayList();
      list.add(new ContextAction("Load", () -> {
         ConfigItemContent configItemContent = this;
         String str = configItemContent.getConfigName();
         ModuleManager moduleManager = RusherHackClient.rusherHackClient.getModuleManager();
         moduleManager.switchConfig(str, true);
      }));
      if (!this.isActive()) {
         list.add(new ContextAction("Delete", () -> {
            this.file.delete();
            this.configsWindow.refreshConfigs();
         }));
      }

      return list;
   }
}
