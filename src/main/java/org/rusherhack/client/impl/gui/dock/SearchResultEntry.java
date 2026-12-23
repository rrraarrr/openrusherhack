package org.rusherhack.client.impl.gui.dock;
import org.rusherhack.client.impl.gui.panel.ClickGuiPanelHandler;
import org.rusherhack.client.impl.manager.ModuleSearchProvider;

import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.client.api.ui.panel.PanelHandlerBase;
import org.rusherhack.core.setting.Setting;

public final class SearchResultEntry extends ModuleSearchProvider {
   private final Setting<?> setting;
   private final String suffix;

   public Setting<?> getSetting() {
      return this.setting;
   }

   @Override
   public Runnable getAction() {
      return () -> {
         PanelHandlerBase panelHandlerBase;
         if ((panelHandlerBase = RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler()) instanceof ClickGuiPanelHandler) {
            ClickGuiPanelHandler clickGuiPanelHandler = (ClickGuiPanelHandler)panelHandlerBase;
            clickGuiPanelHandler.focusItem(this.getModule(), null);
            clickGuiPanelHandler.focusItem(this.getModule(), this.setting);
         }
      };
   }

   public SearchResultEntry(IModule module, Setting<?> setting2, String str) {
      super(module);
      this.setting = setting2;
      this.suffix = str;
   }

   @Override
   public String getDisplayText() {
      StringBuilder sb = new StringBuilder(this.setting.getDisplayName());

      for (Setting setting2 = this.setting.getParent(); setting2 != null; ) {
         sb.insert(0, setting2.getDisplayName() + " -> ");
         setting2 = setting2.getParent();
      }

      if (!this.suffix.isEmpty()) {
         sb.append(" -> ").append(this.suffix);
      }

      return super.getDisplayText() + " -> " + sb;
   }

   public SearchResultEntry(IModule module, Setting<?> setting2) {
      this(module, setting2, "");
   }
}
