package org.rusherhack.client.impl.gui.window;
import org.rusherhack.client.impl.gui.console.ConfigProfileText;
import org.rusherhack.client.impl.gui.list.ConfigItemContent;
import org.rusherhack.client.impl.manager.ModuleManager;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.internal.EventRusherHack$PostInit;
import org.rusherhack.client.api.feature.window.ResizeableWindow;
import org.rusherhack.client.api.render.graphic.VectorGraphic;
import org.rusherhack.client.api.ui.window.content.ComboContent;
import org.rusherhack.client.api.ui.window.content.ComboContent$AnchorSide;
import org.rusherhack.client.api.ui.window.content.component.ButtonComponent;
import org.rusherhack.client.api.ui.window.context.ContextAction;
import org.rusherhack.client.api.ui.window.view.ListView;
import org.rusherhack.client.api.ui.window.view.ListView$Column;
import org.rusherhack.client.api.ui.window.view.TabbedView;
import org.rusherhack.client.api.ui.window.view.WindowView;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class ConfigsWindow extends ResizeableWindow {
   private final TabbedView tabbedView;
   private final ArrayList<ConfigItemContent> configItemContentList = new ArrayList<>();
   public final ListView<ConfigItemContent> listView;
   public final ListView$Column nameColumn;
   public static ConfigsWindow INSTANCE;

   @Override
   public WindowView getRootView() {
      return this.tabbedView;
   }

   public void refreshConfigs() {
      this.configItemContentList.clear();
      Iterator it = RusherHackClient.rusherHackClient.getModuleManager().getConfigFiles().iterator();

      while (it.hasNext()) {
         File file = (File)it.next();
         this.configItemContentList.add(new ConfigItemContent(this, this, file));
      }

      this.listView.resort();
   }

   @Subscribe
   private void onRusherHackPostInit(EventRusherHack$PostInit postInit) {
      this.refreshConfigs();
   }

   public ConfigsWindow() {
      super("Configs", 150.0, 310.0, 140.0, 100.0);
      INSTANCE = this;

      ConfigsWindow configsWindow;
      label13: {
         try {
            this.setIcon(new VectorGraphic("rusherhack/graphics/windows/configs_window.svg", 64, 64));
         } catch (Exception e) {
            RusherHackClient.logger.error("Failed to load icon for Configs window", new Object[]{e});
            configsWindow = this;
            break label13;
         }

         configsWindow = this;
      }

      configsWindow.setMinHeight(100.0);
      this.setMinWidth(100.0);
      this.setHidden(true);
      this.listView = new ListView<>("Profiles", this, this.configItemContentList);
      this.listView.getContextMenu().add(new ContextAction("New", () -> RusherHackAPI.getWindowManager().popupWindow(new CreateProfilePopup(this))));
      this.listView.setDeleteCallback(a -> {
         if (!a.isActive()) {
            a.file.delete();
            this.refreshConfigs();
         }
      });
      this.nameColumn = this.listView.addColumn("Name");
      ConfigProfileText configProfileText = new ConfigProfileText(this, this);
      ButtonComponent buttonComponent = new ButtonComponent(this, "Create", () -> RusherHackAPI.getWindowManager().popupWindow(new CreateProfilePopup(this)));
      ButtonComponent buttonComponent2;
      (buttonComponent2 = new ButtonComponent(this, "Load", () -> {
         ConfigItemContent configItemContent;
         if ((configItemContent = this.listView.getSelectedItem()) != null) {
            ModuleManager moduleManager = RusherHackClient.rusherHackClient.getModuleManager();
            String str = configItemContent.getConfigName();
            moduleManager.switchConfig(str, true);
         }
      })).setPredicate(a2 -> {
         if (this.listView.getSelectedItem() != null && !this.listView.getSelectedItem().isActive()) {
            return true;
         } else {
            return false;
         }
      });
      ComboContent comboContent = new ComboContent(this);
      comboContent.addContent(buttonComponent2, ComboContent$AnchorSide.RIGHT);
      comboContent.addContent(buttonComponent, ComboContent$AnchorSide.RIGHT);
      this.tabbedView = new TabbedView(this, List.of(this.listView, configProfileText, comboContent));
      RusherHackClient.eventBus.subscribe(this);
   }
}
