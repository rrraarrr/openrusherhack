package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.gui.panel.ClickGuiPanelHandler;

import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.client.api.ui.panel.PanelHandlerBase;

public class ModuleSearchProvider implements ISearchProvider {
   private final IModule module;

   @Override
   public Runnable getAction() {
      return () -> {
         PanelHandlerBase panelHandlerBase;
         if ((panelHandlerBase = RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler()) instanceof ClickGuiPanelHandler) {
            ((ClickGuiPanelHandler)panelHandlerBase).focusItem(this.module, null);
         }
      };
   }

   public IModule getModule() {
      return this.module;
   }

   public ModuleSearchProvider(IModule module2) {
      this.module = module2;
   }

   @Override
   public String getDisplayText() {
      return this.module.getCategory().getDisplayName() + " -> " + this.module.getDisplayName();
   }
}
